package com.incidentcommander.remediation.infrastructure.persistence.entity;

import com.incidentcommander.remediation.infrastructure.persistence.converter.ListToJsonConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "approval_requests", schema = "remediation")
public class ApprovalRequestEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "remediation_action_id", nullable = false)
    private String remediationActionId;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "required_approvers", columnDefinition = "TEXT")
    private List<String> requiredApprovers;

    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "current_approvals", columnDefinition = "TEXT")
    private List<String> currentApprovals;

    @Convert(converter = ListToJsonConverter.class)
    @Column(name = "current_rejections", columnDefinition = "TEXT")
    private List<String> currentRejections;

    @Column(name = "required_approval_count")
    private int requiredApprovalCount;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    public ApprovalRequestEntity() {
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getRemediationActionId() { return remediationActionId; }
    public void setRemediationActionId(String remediationActionId) { this.remediationActionId = remediationActionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getRequiredApprovers() { return requiredApprovers; }
    public void setRequiredApprovers(List<String> requiredApprovers) { this.requiredApprovers = requiredApprovers; }

    public List<String> getCurrentApprovals() { return currentApprovals; }
    public void setCurrentApprovals(List<String> currentApprovals) { this.currentApprovals = currentApprovals; }

    public List<String> getCurrentRejections() { return currentRejections; }
    public void setCurrentRejections(List<String> currentRejections) { this.currentRejections = currentRejections; }

    public int getRequiredApprovalCount() { return requiredApprovalCount; }
    public void setRequiredApprovalCount(int requiredApprovalCount) { this.requiredApprovalCount = requiredApprovalCount; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
