package com.incidentcommander.remediation.domain.model;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.common.enums.RemediationStatus;
import com.incidentcommander.common.exception.RemediationException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RemediationAction {

    private String id;
    private String incidentId;
    private ActionType actionType;
    private ActionCategory category;
    private String targetResource;
    private String namespace;
    private Map<String, String> parameters;
    private RemediationStatus status;
    private String requestedBy;
    private String reason;
    private String approvalRequestId;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant executedAt;
    private String executionLog;
    private boolean rollbackAvailable;

    public RemediationAction() {
    }

    public RemediationAction(
            String incidentId,
            ActionType actionType,
            ActionCategory category,
            String targetResource,
            String namespace,
            Map<String, String> parameters,
            String requestedBy,
            String reason) {
        this.id = UUID.randomUUID().toString();
        this.incidentId = incidentId;
        this.actionType = actionType;
        this.category = category;
        this.targetResource = targetResource;
        this.namespace = namespace;
        this.parameters = parameters != null ? new HashMap<>(parameters) : new HashMap<>();
        this.status = RemediationStatus.PENDING;
        this.requestedBy = requestedBy;
        this.reason = reason;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        this.rollbackAvailable = false;
    }

    public void markPendingApproval(String approvalRequestId) {
        if (this.status != RemediationStatus.PENDING) {
            throw new RemediationException(
                    "Cannot mark as pending approval from status: " + this.status);
        }
        this.approvalRequestId = approvalRequestId;
        this.status = RemediationStatus.PENDING_APPROVAL;
        this.updatedAt = Instant.now();
    }

    public void approve() {
        if (this.status != RemediationStatus.PENDING_APPROVAL) {
            throw new RemediationException(
                    "Cannot approve remediation from status: " + this.status);
        }
        this.status = RemediationStatus.APPROVED;
        this.updatedAt = Instant.now();
    }

    public void reject(String reason) {
        if (this.status != RemediationStatus.PENDING_APPROVAL) {
            throw new RemediationException(
                    "Cannot reject remediation from status: " + this.status);
        }
        this.status = RemediationStatus.REJECTED;
        this.reason = reason;
        this.updatedAt = Instant.now();
    }

    public void startExecution() {
        if (this.status != RemediationStatus.PENDING && this.status != RemediationStatus.APPROVED) {
            throw new RemediationException(
                    "Cannot start execution from status: " + this.status);
        }
        this.status = RemediationStatus.EXECUTING;
        this.updatedAt = Instant.now();
    }

    public void complete(String executionLog) {
        if (this.status != RemediationStatus.EXECUTING) {
            throw new RemediationException(
                    "Cannot complete remediation from status: " + this.status);
        }
        this.status = RemediationStatus.EXECUTED;
        this.executionLog = executionLog;
        this.executedAt = Instant.now();
        this.updatedAt = Instant.now();
        this.rollbackAvailable = true;
    }

    public void fail(String errorMessage) {
        if (this.status != RemediationStatus.EXECUTING) {
            throw new RemediationException(
                    "Cannot fail remediation from status: " + this.status);
        }
        this.status = RemediationStatus.FAILED;
        this.executionLog = errorMessage;
        this.updatedAt = Instant.now();
    }

    public void rollback() {
        if (this.status != RemediationStatus.EXECUTED) {
            throw new RemediationException(
                    "Cannot rollback remediation from status: " + this.status);
        }
        this.status = RemediationStatus.ROLLED_BACK;
        this.rollbackAvailable = false;
        this.updatedAt = Instant.now();
    }

    // Getters
    public String getId() { return id; }
    public String getIncidentId() { return incidentId; }
    public ActionType getActionType() { return actionType; }
    public ActionCategory getCategory() { return category; }
    public String getTargetResource() { return targetResource; }
    public String getNamespace() { return namespace; }
    public Map<String, String> getParameters() { return parameters; }
    public RemediationStatus getStatus() { return status; }
    public String getRequestedBy() { return requestedBy; }
    public String getReason() { return reason; }
    public String getApprovalRequestId() { return approvalRequestId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getExecutedAt() { return executedAt; }
    public String getExecutionLog() { return executionLog; }
    public boolean isRollbackAvailable() { return rollbackAvailable; }

    // Setters (for mapper / reconstitution from persistence)
    public void setId(String id) { this.id = id; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }
    public void setActionType(ActionType actionType) { this.actionType = actionType; }
    public void setCategory(ActionCategory category) { this.category = category; }
    public void setTargetResource(String targetResource) { this.targetResource = targetResource; }
    public void setNamespace(String namespace) { this.namespace = namespace; }
    public void setParameters(Map<String, String> parameters) { this.parameters = parameters; }
    public void setStatus(RemediationStatus status) { this.status = status; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public void setReason(String reason) { this.reason = reason; }
    public void setApprovalRequestId(String approvalRequestId) { this.approvalRequestId = approvalRequestId; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public void setExecutedAt(Instant executedAt) { this.executedAt = executedAt; }
    public void setExecutionLog(String executionLog) { this.executionLog = executionLog; }
    public void setRollbackAvailable(boolean rollbackAvailable) { this.rollbackAvailable = rollbackAvailable; }
}
