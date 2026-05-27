package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ApprovalStatus;
import com.incidentcommander.common.enums.RemediationStatus;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RemediationActionDto(
        UUID id,
        UUID incidentId,
        String actionType,
        ActionCategory category,
        String targetResource,
        String namespace,
        Map<String, String> parameters,
        RemediationStatus status,
        String requestedBy,
        Instant requestedAt,
        String approvedBy,
        Instant approvedAt,
        Instant executedAt,
        String executionResult,
        String reason,
        Double aiConfidence,
        ApprovalRequestDto approvalRequest
) {}
