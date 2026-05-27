package com.incidentcommander.telemetry.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NormalizedMetric(
        String serviceName,
        String metricName,
        String metricType,
        Double value,
        Instant timestamp,
        Map<String, String> labels,
        String unit,
        Instant ingestedAt
) {}
