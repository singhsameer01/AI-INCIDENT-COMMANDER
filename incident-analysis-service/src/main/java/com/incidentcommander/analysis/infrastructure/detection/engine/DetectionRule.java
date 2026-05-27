package com.incidentcommander.analysis.infrastructure.detection.engine;

import com.incidentcommander.analysis.domain.model.DetectionContext;

import java.util.Optional;

/**
 * Strategy interface for a single detection rule. Each implementation encodes
 * one observable failure pattern (e.g. error spike, consumer lag, crash loop).
 */
public interface DetectionRule {

    /**
     * Returns the unique name of this rule, used for logging and incident tagging.
     */
    String getName();

    /**
     * Evaluates the rule against the supplied detection context.
     *
     * @param context aggregated telemetry for a service window
     * @return a non-empty {@link DetectionResult} when the rule fires, or
     *         {@link Optional#empty()} when the condition is not met
     */
    Optional<DetectionResult> evaluate(DetectionContext context);
}
