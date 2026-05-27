package com.incidentcommander.remediation.domain.service;

import com.incidentcommander.common.exception.ApprovalException;
import com.incidentcommander.remediation.domain.model.ApprovalRequest;

public class DualApprovalValidator {

    public void validate(ApprovalRequest request, String approverId) {
        if (request.isExpired()) {
            throw new ApprovalException("Approval request has expired for remediation: "
                    + request.getRemediationActionId());
        }
        if (request.getCurrentApprovals().contains(approverId)) {
            throw new ApprovalException(
                    "Approver '" + approverId + "' has already approved this request. "
                    + "Dual approval requires a different approver.");
        }
        if (request.getStatus().isTerminal()) {
            throw new ApprovalException(
                    "Approval request is already in a terminal state: " + request.getStatus());
        }
    }
}
