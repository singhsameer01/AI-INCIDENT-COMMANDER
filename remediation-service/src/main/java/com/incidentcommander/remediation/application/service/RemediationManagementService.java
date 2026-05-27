package com.incidentcommander.remediation.application.service;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.common.enums.RemediationStatus;
import com.incidentcommander.common.event.AuditEvent;
import com.incidentcommander.common.exception.RemediationException;
import com.incidentcommander.remediation.application.port.in.ApproveRemediationUseCase;
import com.incidentcommander.remediation.application.port.in.ExecuteRemediationUseCase;
import com.incidentcommander.remediation.application.port.in.GetRemediationUseCase;
import com.incidentcommander.remediation.application.port.in.ListRemediationsUseCase;
import com.incidentcommander.remediation.application.port.out.ApprovalRepositoryPort;
import com.incidentcommander.remediation.application.port.out.KubernetesExecutorPort;
import com.incidentcommander.remediation.application.port.out.RemediationEventPublisherPort;
import com.incidentcommander.remediation.application.port.out.RemediationRepositoryPort;
import com.incidentcommander.remediation.domain.model.ApprovalRequest;
import com.incidentcommander.remediation.domain.model.RemediationAction;
import com.incidentcommander.remediation.domain.service.ApprovalWorkflowService;
import com.incidentcommander.remediation.domain.service.DualApprovalValidator;
import com.incidentcommander.remediation.domain.service.RemediationCategoryResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@Service
public class RemediationManagementService
        implements ExecuteRemediationUseCase, ApproveRemediationUseCase,
                   GetRemediationUseCase, ListRemediationsUseCase {

    private static final Logger log = LoggerFactory.getLogger(RemediationManagementService.class);

    private final RemediationRepositoryPort remediationRepository;
    private final ApprovalRepositoryPort approvalRepository;
    private final KubernetesExecutorPort kubernetesExecutor;
    private final RemediationEventPublisherPort eventPublisher;
    private final RemediationCategoryResolver categoryResolver;
    private final ApprovalWorkflowService approvalWorkflowService;
    private final DualApprovalValidator dualApprovalValidator;

    public RemediationManagementService(
            RemediationRepositoryPort remediationRepository,
            ApprovalRepositoryPort approvalRepository,
            KubernetesExecutorPort kubernetesExecutor,
            RemediationEventPublisherPort eventPublisher,
            RemediationCategoryResolver categoryResolver,
            ApprovalWorkflowService approvalWorkflowService,
            DualApprovalValidator dualApprovalValidator) {
        this.remediationRepository = remediationRepository;
        this.approvalRepository = approvalRepository;
        this.kubernetesExecutor = kubernetesExecutor;
        this.eventPublisher = eventPublisher;
        this.categoryResolver = categoryResolver;
        this.approvalWorkflowService = approvalWorkflowService;
        this.dualApprovalValidator = dualApprovalValidator;
    }

    @Override
    public Mono<RemediationAction> execute(
            String incidentId,
            ActionType actionType,
            String targetResource,
            String namespace,
            Map<String, String> parameters,
            String requestedBy,
            String reason) {

        ActionCategory category = categoryResolver.resolve(actionType);
        RemediationAction action = new RemediationAction(
                incidentId, actionType, category, targetResource,
                namespace, parameters, requestedBy, reason);

        if (category == ActionCategory.SAFE) {
            return executeSafeAction(action);
        } else {
            return executeWithApproval(action);
        }
    }

    private Mono<RemediationAction> executeSafeAction(RemediationAction action) {
        action.startExecution();
        return remediationRepository.save(action)
                .flatMap(saved -> dispatchToKubernetes(saved)
                        .flatMap(result -> {
                            saved.complete(result);
                            return remediationRepository.save(saved);
                        })
                        .onErrorResume(ex -> {
                            log.error("Kubernetes execution failed for action {}: {}",
                                    saved.getId(), ex.getMessage());
                            saved.fail(ex.getMessage());
                            return remediationRepository.save(saved);
                        }))
                .flatMap(saved -> publishAudit(saved, "REMEDIATION_EXECUTED").thenReturn(saved));
    }

    private Mono<RemediationAction> executeWithApproval(RemediationAction action) {
        ApprovalRequest approvalRequest = approvalWorkflowService.createApprovalRequest(
                action.getId(), action.getCategory(), action.getRequestedBy());
        action.markPendingApproval(approvalRequest.getId());

        return remediationRepository.save(action)
                .flatMap(savedAction -> approvalRepository.save(approvalRequest)
                        .thenReturn(savedAction))
                .flatMap(savedAction -> publishAudit(savedAction, "REMEDIATION_PENDING_APPROVAL")
                        .thenReturn(savedAction));
    }

    @Override
    public Mono<ApprovalRequest> approve(
            String remediationId,
            String approverId,
            boolean approved,
            String comment) {

        return remediationRepository.findById(remediationId)
                .switchIfEmpty(Mono.error(new RemediationException(
                        "Remediation action not found: " + remediationId)))
                .flatMap(action -> approvalRepository.findByRemediationActionId(action.getId())
                        .switchIfEmpty(Mono.error(new RemediationException(
                                "Approval request not found for remediation: " + remediationId)))
                        .flatMap(approvalRequest -> processApprovalDecision(
                                action, approvalRequest, approverId, approved, comment)));
    }

    private Mono<ApprovalRequest> processApprovalDecision(
            RemediationAction action,
            ApprovalRequest approvalRequest,
            String approverId,
            boolean approved,
            String comment) {

        dualApprovalValidator.validate(approvalRequest, approverId);

        if (approved) {
            approvalRequest.addApproval(approverId);
        } else {
            approvalRequest.addRejection(approverId, comment);
        }

        if (approvalRequest.getStatus().name().equals("APPROVED")) {
            action.approve();
            return approvalRepository.save(approvalRequest)
                    .flatMap(savedApproval -> executeApprovedAction(action)
                            .thenReturn(savedApproval));
        } else if (approvalRequest.getStatus().name().equals("REJECTED")) {
            action.reject(comment != null ? comment : "Rejected by " + approverId);
            return remediationRepository.save(action)
                    .flatMap(savedAction -> approvalRepository.save(approvalRequest))
                    .flatMap(savedApproval -> publishAudit(action, "REMEDIATION_REJECTED")
                            .thenReturn(savedApproval));
        }

        return approvalRepository.save(approvalRequest);
    }

    private Mono<RemediationAction> executeApprovedAction(RemediationAction action) {
        action.startExecution();
        return remediationRepository.save(action)
                .flatMap(saved -> dispatchToKubernetes(saved)
                        .flatMap(result -> {
                            saved.complete(result);
                            return remediationRepository.save(saved);
                        })
                        .onErrorResume(ex -> {
                            log.error("Kubernetes execution failed for approved action {}: {}",
                                    saved.getId(), ex.getMessage());
                            saved.fail(ex.getMessage());
                            return remediationRepository.save(saved);
                        }))
                .flatMap(saved -> publishAudit(saved, "REMEDIATION_EXECUTED").thenReturn(saved));
    }

    private Mono<String> dispatchToKubernetes(RemediationAction action) {
        return switch (action.getActionType()) {
            case RESTART_POD, RESTART_SERVICE ->
                    kubernetesExecutor.restartPod(action.getNamespace(), action.getTargetResource())
                            .onErrorResume(ex -> Mono.error(new RemediationException(
                                    "Failed to restart pod: " + ex.getMessage(), ex)));
            case SCALE_DEPLOYMENT -> {
                int replicas = Integer.parseInt(
                        action.getParameters().getOrDefault("replicas", "1"));
                yield kubernetesExecutor.scaleDeployment(
                        action.getNamespace(), action.getTargetResource(), replicas)
                        .onErrorResume(ex -> Mono.error(new RemediationException(
                                "Failed to scale deployment: " + ex.getMessage(), ex)));
            }
            case ROLLBACK_DEPLOYMENT ->
                    kubernetesExecutor.rollbackDeployment(action.getNamespace(), action.getTargetResource())
                            .onErrorResume(ex -> Mono.error(new RemediationException(
                                    "Failed to rollback deployment: " + ex.getMessage(), ex)));
            case PAUSE_KAFKA_CONSUMER ->
                    kubernetesExecutor.pauseKafkaConsumer(action.getNamespace(), action.getTargetResource())
                            .onErrorResume(ex -> Mono.error(new RemediationException(
                                    "Failed to pause Kafka consumer: " + ex.getMessage(), ex)));
            case MASS_RESTART ->
                    kubernetesExecutor.restartPod(action.getNamespace(), action.getTargetResource())
                            .onErrorResume(ex -> Mono.error(new RemediationException(
                                    "Failed to execute mass restart: " + ex.getMessage(), ex)));
            case CLEAR_CACHE, REROUTE_TRAFFIC, DB_FAILOVER,
                 NETWORK_PARTITION_RECOVERY, TRIGGER_ALERT ->
                    Mono.just("Action " + action.getActionType() + " dispatched for "
                            + action.getTargetResource());
        };
    }

    private Mono<Void> publishAudit(RemediationAction action, String eventType) {
        AuditEvent auditEvent = new AuditEvent(
                eventType,
                action.getRequestedBy(),
                "SRE",
                action.getActionType().name(),
                "RemediationAction",
                action.getId(),
                null,
                null,
                null,
                null,
                null,
                action.getStatus().name(),
                null,
                Instant.now());
        return eventPublisher.publishAudit(auditEvent)
                .onErrorResume(ex -> {
                    log.warn("Failed to publish audit event for action {}: {}", action.getId(), ex.getMessage());
                    return Mono.empty();
                });
    }

    @Override
    public Mono<RemediationAction> getById(String id) {
        return remediationRepository.findById(id)
                .switchIfEmpty(Mono.error(new RemediationException(
                        "Remediation action not found: " + id)));
    }

    @Override
    public Flux<RemediationAction> listByIncident(String incidentId) {
        return remediationRepository.findByIncidentId(incidentId);
    }

    @Override
    public Flux<RemediationAction> listPendingApproval() {
        return remediationRepository.findByStatus(RemediationStatus.PENDING_APPROVAL);
    }
}
