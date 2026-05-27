package com.incidentcommander.analysis.infrastructure.detection.engine;

import com.incidentcommander.common.enums.IncidentSeverity;

import java.util.List;

/**
 * Immutable result produced by a {@link DetectionRule} when its condition is met.
 *
 * @param ruleName         name of the rule that fired
 * @param severity         calculated severity of the detected condition
 * @param title            short, human-readable title for the prospective incident
 * @param primaryService   service identified as the primary source of the issue
 * @param affectedServices list of all services affected (may include downstream services)
 * @param description      detailed description of the detected condition
 */
public record DetectionResult(
        String ruleName,
        IncidentSeverity severity,
        String title,
        String primaryService,
        List<String> affectedServices,
        String description
) {}
