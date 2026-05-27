package com.incidentcommander.ai.domain.model;

import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.common.enums.RiskLevel;

/**
 * Immutable value object representing a single remediation suggestion ranked by effectiveness.
 */
public record RemediationSuggestion(
        int rank,
        ActionType actionType,
        ActionCategory category,
        String description,
        String expectedOutcome,
        RiskLevel riskLevel,
        boolean requiresApproval,
        double confidence
) {}
