package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.ApprovalStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApprovalRequestDto(
        UUID id,
        UUID remediationActionId,
        ApprovalStatus status,
        List<String> requiredApprovers,
        int minApprovalsRequired,
        Instant expiresAt,
        Instant createdAt
) {}
