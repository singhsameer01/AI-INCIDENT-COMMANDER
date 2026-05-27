package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AIAnalysisResponseEvent(
        UUID requestId,
        UUID incidentId,
        UUID analysisId,
        boolean success,
        String errorMessage,
        Instant completedAt
) {}
