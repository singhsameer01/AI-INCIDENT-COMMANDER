package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.ActionCategory;
import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.common.enums.RiskLevel;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RemediationSuggestionDto(
        Integer rank,
        ActionType actionType,
        ActionCategory category,
        String description,
        String expectedOutcome,
        RiskLevel riskLevel,
        Integer estimatedEffectMinutes,
        boolean requiresApproval,
        Double confidence
) {}
