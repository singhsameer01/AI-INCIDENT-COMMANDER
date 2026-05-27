package com.incidentcommander.ai.domain.model;

import com.incidentcommander.common.enums.ContributingFactorType;

/**
 * Immutable value object representing a contributing factor in a root cause analysis.
 */
public record ContributingFactor(
        String factor,
        String service,
        double weight,
        String evidence,
        ContributingFactorType type
) {}
