package com.incidentcommander.analysis.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Value object carrying all telemetry context needed by detection rules for a given
 * service and time window. Instances are constructed by the Kafka consumers after
 * aggregating raw telemetry and are passed to the {@code RuleBasedDetectionEngine}.
 */
public record DetectionContext(
        String serviceName,
        Instant windowStart,
        Instant windowEnd,
        Map<String, Double> metrics,
        long errorCount,
        long totalCount,
        List<String> recentErrors,
        String deploymentId
) {}
