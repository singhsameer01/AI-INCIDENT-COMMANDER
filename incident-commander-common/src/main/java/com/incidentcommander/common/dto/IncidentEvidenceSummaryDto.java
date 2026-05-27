package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentEvidenceSummaryDto(
        UUID id,
        String evidenceType,
        String sourceSystem,
        Instant collectedAt,
        String summary,
        Double relevanceScore
) {}
