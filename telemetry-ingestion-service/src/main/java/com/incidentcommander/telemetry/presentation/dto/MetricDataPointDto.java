package com.incidentcommander.telemetry.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Represents a single metric data point. {@code timestampMs} is epoch-milliseconds;
 * when absent the ingestion time is used.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MetricDataPointDto(
        String serviceName,
        String metricName,
        String metricType,
        Double value,
        Long timestampMs,
        Map<String, String> labels,
        String unit
) {}
