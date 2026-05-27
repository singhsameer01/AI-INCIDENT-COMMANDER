package com.incidentcommander.ai.domain.model;

import java.util.List;

/**
 * Immutable value object representing the result of a root cause analysis.
 */
public record RootCauseAnalysis(
        String rootCauseSummary,
        double confidenceScore,
        List<ContributingFactor> contributingFactors,
        List<String> reasoningSteps,
        String impactAssessment
) {
    public RootCauseAnalysis {
        contributingFactors = contributingFactors != null ? List.copyOf(contributingFactors) : List.of();
        reasoningSteps = reasoningSteps != null ? List.copyOf(reasoningSteps) : List.of();
    }
}
