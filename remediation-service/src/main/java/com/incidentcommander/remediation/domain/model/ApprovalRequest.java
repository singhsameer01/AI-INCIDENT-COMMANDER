package com.incidentcommander.remediation.domain.model;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ApprovalStatus;
import com.incidentcommander.common.exception.ApprovalException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ApprovalRequest {

    private String id;
    private String remediationActionId;
    private ApprovalStatus status;
    private List<String> requiredApprovers;
    private List<String> currentApprovals;
    private List<String> currentRejections;
    private int requiredApprovalCount;
    private Instant createdAt;
    private Instant expiresAt;
    private String rejectionReason;

    public ApprovalRequest() {
    }

    public ApprovalRequest(
            String remediationActionId,
            ActionCategory category,
            List<String> requiredApprovers,
            Instant expiresAt) {
        this.id = UUID.randomUUID().toString();
        this.remediationActionId = remediationActionId;
        this.status = ApprovalStatus.PENDING;
        this.requiredApprovers = requiredApprovers != null ? new ArrayList<>(requiredApprovers) : new ArrayList<>();
        this.currentApprovals = new ArrayList<>();
        this.currentRejections = new ArrayList<>();
        this.requiredApprovalCount = category == ActionCategory.DANGEROUS ? 2 : 1;
        this.createdAt = Instant.now();
        this.expiresAt = expiresAt;
    }

    public void addApproval(String approverId) {
        if (this.status.isTerminal()) {
            throw new ApprovalException("Approval request is already in terminal state: " + this.status);
        }
        if (!currentApprovals.contains(approverId)) {
            currentApprovals.add(approverId);
        }
        if (currentApprovals.size() >= requiredApprovalCount) {
            this.status = ApprovalStatus.APPROVED;
        }
    }

    public void addRejection(String approverId, String reason) {
        if (this.status.isTerminal()) {
            throw new ApprovalException("Approval request is already in terminal state: " + this.status);
        }
        if (!currentRejections.contains(approverId)) {
            currentRejections.add(approverId);
        }
        this.status = ApprovalStatus.REJECTED;
        this.rejectionReason = reason;
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }

    public void expire() {
        this.status = ApprovalStatus.EXPIRED;
    }

    // Getters
    public String getId() { return id; }
    public String getRemediationActionId() { return remediationActionId; }
    public ApprovalStatus getStatus() { return status; }
    public List<String> getRequiredApprovers() { return requiredApprovers; }
    public List<String> getCurrentApprovals() { return currentApprovals; }
    public List<String> getCurrentRejections() { return currentRejections; }
    public int getRequiredApprovalCount() { return requiredApprovalCount; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public String getRejectionReason() { return rejectionReason; }

    // Setters (for mapper / reconstitution from persistence)
    public void setId(String id) { this.id = id; }
    public void setRemediationActionId(String remediationActionId) { this.remediationActionId = remediationActionId; }
    public void setStatus(ApprovalStatus status) { this.status = status; }
    public void setRequiredApprovers(List<String> requiredApprovers) { this.requiredApprovers = requiredApprovers; }
    public void setCurrentApprovals(List<String> currentApprovals) { this.currentApprovals = currentApprovals; }
    public void setCurrentRejections(List<String> currentRejections) { this.currentRejections = currentRejections; }
    public void setRequiredApprovalCount(int requiredApprovalCount) { this.requiredApprovalCount = requiredApprovalCount; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
