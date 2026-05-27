package com.incidentcommander.remediation.domain.service;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.remediation.domain.model.ApprovalRequest;

import java.time.Instant;
import java.util.List;

public class ApprovalWorkflowService {

    private final int approvalExpiryMinutes;

    public ApprovalWorkflowService(int approvalExpiryMinutes) {
        this.approvalExpiryMinutes = approvalExpiryMinutes;
    }

    public ApprovalWorkflowService() {
        this(30);
    }

    public ApprovalRequest createApprovalRequest(
            String remediationActionId,
            ActionCategory category,
            String requestedBy) {

        List<String> requiredApprovers = category == ActionCategory.DANGEROUS
                ? List.of("ROLE_ADMIN", "ROLE_SRE")
                : List.of("ROLE_SRE");

        Instant expiresAt = Instant.now().plusSeconds((long) approvalExpiryMinutes * 60);

        return new ApprovalRequest(remediationActionId, category, requiredApprovers, expiresAt);
    }
}
