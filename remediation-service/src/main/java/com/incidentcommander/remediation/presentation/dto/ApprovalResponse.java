package com.incidentcommander.remediation.presentation.dto;

import com.incidentcommander.common.enums.ApprovalStatus;

import java.time.Instant;

public record ApprovalResponse(
        String id,
        String remediationActionId,
        ApprovalStatus status,
        int requiredApprovalCount,
        int currentApprovalCount,
        Instant expiresAt
) {}
