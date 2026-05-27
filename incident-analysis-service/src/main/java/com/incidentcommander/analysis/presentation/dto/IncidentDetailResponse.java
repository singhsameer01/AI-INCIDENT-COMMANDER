package com.incidentcommander.analysis.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Full incident detail response including evidence summaries and analysis placeholder.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentDetailResponse(
        UUID id,
        String title,
        String description,
        IncidentSeverity severity,
        IncidentStatus status,
        Instant detectedAt,
        Instant acknowledgedAt,
        Instant resolvedAt,
        Instant closedAt,
        String primaryService,
        List<String> affectedServices,
        String detectionRule,
        String deploymentCorrelationId,
        String assignedTo,
        Map<String, String> tags,
        Instant createdAt,
        Instant updatedAt,
        List<EvidenceSummary> evidenceSummaries,
        String latestAnalysis
) {

    /**
     * Condensed evidence summary embedded in the detail response.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EvidenceSummary(
            UUID id,
            String evidenceType,
            String sourceSystem,
            Instant collectedAt,
            String summary,
            Double relevanceScore
    ) {}
}
