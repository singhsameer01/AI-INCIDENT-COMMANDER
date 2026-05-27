package com.incidentcommander.remediation.presentation.rest;

import com.incidentcommander.remediation.application.service.RemediationManagementService;
import com.incidentcommander.remediation.domain.model.ApprovalRequest;
import com.incidentcommander.remediation.domain.model.RemediationAction;
import com.incidentcommander.remediation.presentation.dto.ApprovalDecisionRequest;
import com.incidentcommander.remediation.presentation.dto.ApprovalResponse;
import com.incidentcommander.remediation.presentation.dto.ExecuteRemediationRequest;
import com.incidentcommander.remediation.presentation.dto.RemediationActionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Tag(name = "Remediation", description = "Incident remediation execution and approval")
@RestController
@RequestMapping("/remediation")
public class RemediationController {

    private final RemediationManagementService service;

    public RemediationController(RemediationManagementService service) {
        this.service = service;
    }

    @Operation(summary = "Execute remediation action")
    @PostMapping("/execute")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Mono<RemediationActionResponse> executeRemediation(
            @Valid @RequestBody ExecuteRemediationRequest request) {
        return service.execute(
                        request.incidentId(),
                        request.actionType(),
                        request.targetResource(),
                        request.namespace(),
                        request.parameters(),
                        request.requestedBy(),
                        request.reason())
                .map(this::toResponse);
    }

    @Operation(summary = "List remediations by incident")
    @GetMapping
    public Flux<RemediationActionResponse> listRemediations(
            @RequestParam(required = false) String incidentId) {
        if (incidentId != null && !incidentId.isBlank()) {
            return service.listByIncident(incidentId).map(this::toResponse);
        }
        return service.listPendingApproval().map(this::toResponse);
    }

    @Operation(summary = "Get remediation details")
    @GetMapping("/{id}")
    public Mono<RemediationActionResponse> getRemediation(@PathVariable String id) {
        return service.getById(id).map(this::toResponse);
    }

    @Operation(summary = "Approve or reject a remediation")
    @PostMapping("/{id}/approve")
    public Mono<ApprovalResponse> approveRemediation(
            @PathVariable String id,
            @Valid @RequestBody ApprovalDecisionRequest request) {
        return service.approve(id, request.approverId(), request.approved(), request.comment())
                .map(this::toApprovalResponse);
    }

    private RemediationActionResponse toResponse(RemediationAction action) {
        return new RemediationActionResponse(
                action.getId(),
                action.getIncidentId(),
                action.getActionType(),
                action.getCategory(),
                action.getTargetResource(),
                action.getNamespace(),
                action.getStatus(),
                action.getRequestedBy(),
                action.getCreatedAt(),
                action.getExecutedAt(),
                action.getExecutionLog(),
                action.getApprovalRequestId());
    }

    private ApprovalResponse toApprovalResponse(ApprovalRequest approval) {
        return new ApprovalResponse(
                approval.getId(),
                approval.getRemediationActionId(),
                approval.getStatus(),
                approval.getRequiredApprovalCount(),
                approval.getCurrentApprovals() != null ? approval.getCurrentApprovals().size() : 0,
                approval.getExpiresAt());
    }
}
