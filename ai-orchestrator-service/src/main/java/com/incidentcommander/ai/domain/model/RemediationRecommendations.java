package com.incidentcommander.ai.domain.model;

import java.util.List;

/**
 * Immutable value object wrapping a prioritized list of remediation suggestions.
 */
public record RemediationRecommendations(
        List<RemediationSuggestion> suggestions
) {
    public RemediationRecommendations {
        suggestions = suggestions != null ? List.copyOf(suggestions) : List.of();
    }
}
