package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AIAnalysisDto(
        UUID id,
        UUID incidentId,
        String analysisType,
        String modelProvider,
        String modelName,
        String rootCauseSummary,
        String rootCauseService,
        Double confidenceScore,
        List<ContributingFactorDto> contributingFactors,
        List<RemediationSuggestionDto> remediationSuggestions,
        List<ReasoningStepDto> reasoningSteps,
        List<KnowledgeDocumentDto> ragDocumentsUsed,
        Integer inputTokens,
        Integer outputTokens,
        Integer latencyMs,
        String status,
        Instant createdAt,
        Instant completedAt
) {}
