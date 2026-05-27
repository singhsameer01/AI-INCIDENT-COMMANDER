package com.incidentcommander.remediation.presentation.dto;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.common.enums.RemediationStatus;

import java.time.Instant;

public record RemediationActionResponse(
        String id,
        String incidentId,
        ActionType actionType,
        ActionCategory category,
        String targetResource,
        String namespace,
        RemediationStatus status,
        String requestedBy,
        Instant createdAt,
        Instant executedAt,
        String executionLog,
        String approvalRequestId
) {}
