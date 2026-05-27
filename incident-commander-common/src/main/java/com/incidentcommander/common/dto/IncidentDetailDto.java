package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentDetailDto(
        UUID id,
        String title,
        IncidentSeverity severity,
        IncidentStatus status,
        String primaryService,
        List<String> affectedServices,
        String detectionRule,
        Instant detectedAt,
        Instant acknowledgedAt,
        Instant resolvedAt,
        String description,
        Map<String, String> tags,
        String assignedTo,
        String deploymentCorrelationId,
        List<IncidentEvidenceSummaryDto> evidence,
        AIAnalysisDto latestAnalysis,
        List<RemediationActionDto> remediationActions,
        Instant createdAt,
        Instant updatedAt
) {}
