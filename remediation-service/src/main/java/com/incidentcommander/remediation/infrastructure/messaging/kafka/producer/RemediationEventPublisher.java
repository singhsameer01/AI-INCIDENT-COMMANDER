package com.incidentcommander.remediation.infrastructure.messaging.kafka.producer;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.NotificationChannel;
import com.incidentcommander.common.enums.NotificationType;
import com.incidentcommander.common.event.AuditEvent;
import com.incidentcommander.common.event.NotificationEvent;
import com.incidentcommander.common.kafka.KafkaTopics;
import com.incidentcommander.remediation.application.port.out.RemediationEventPublisherPort;
import com.incidentcommander.remediation.domain.model.RemediationAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class RemediationEventPublisher implements RemediationEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(RemediationEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public RemediationEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public Mono<Void> publishExecuted(RemediationAction action) {
        return Mono.fromRunnable(() -> {
                    try {
                        Map<String, Object> payload = Map.of(
                                "remediationId", action.getId(),
                                "incidentId", action.getIncidentId() != null ? action.getIncidentId() : "",
                                "actionType", action.getActionType().name(),
                                "status", action.getStatus().name(),
                                "targetResource", action.getTargetResource() != null ? action.getTargetResource() : "",
                                "namespace", action.getNamespace() != null ? action.getNamespace() : "",
                                "executedAt", action.getExecutedAt() != null ? action.getExecutedAt().toString() : "",
                                "executionLog", action.getExecutionLog() != null ? action.getExecutionLog() : "");
                        kafkaTemplate.send(KafkaTopics.REMEDIATION_EXECUTED, action.getId(), payload);
                        log.debug("Published REMEDIATION_EXECUTED event for action: {}", action.getId());
                    } catch (Exception e) {
                        log.error("Failed to publish REMEDIATION_EXECUTED event for action {}: {}",
                                action.getId(), e.getMessage());
                        throw e;
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public Mono<Void> publishAudit(AuditEvent event) {
        return Mono.fromRunnable(() -> {
                    try {
                        String key = event.resourceId() != null ? event.resourceId() : "remediation";
                        kafkaTemplate.send(KafkaTopics.AUDIT_EVENTS, key, event);
                        log.debug("Published AUDIT_EVENTS event: {}", event.eventType());
                    } catch (Exception e) {
                        log.error("Failed to publish AUDIT_EVENTS event: {}", e.getMessage());
                        throw e;
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    @Override
    public Mono<Void> publishNotification(NotificationEvent event) {
        return Mono.fromRunnable(() -> {
                    try {
                        String key = event.incidentId() != null ? event.incidentId().toString() : "remediation";
                        kafkaTemplate.send(KafkaTopics.NOTIFICATIONS_EVENTS, key, event);
                        log.debug("Published NOTIFICATIONS_EVENTS event: {}", event.notificationType());
                    } catch (Exception e) {
                        log.error("Failed to publish NOTIFICATIONS_EVENTS event: {}", e.getMessage());
                        throw e;
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    public Mono<Void> publishApprovalRequiredNotification(RemediationAction action) {
        IncidentSeverity severity = action.getCategory() == ActionCategory.DANGEROUS
                ? IncidentSeverity.P0
                : IncidentSeverity.P1;

        NotificationEvent notification = new NotificationEvent(
                NotificationType.APPROVAL_REQUIRED,
                null,
                severity,
                "Remediation Approval Required",
                "Action " + action.getActionType().name() + " on " + action.getTargetResource()
                        + " requires approval. Category: " + action.getCategory(),
                List.of("ROLE_SRE", "ROLE_ADMIN"),
                NotificationChannel.SLACK,
                Map.of(
                        "remediationId", action.getId(),
                        "actionType", action.getActionType().name(),
                        "category", action.getCategory().name()),
                Instant.now());

        return publishNotification(notification);
    }
}
