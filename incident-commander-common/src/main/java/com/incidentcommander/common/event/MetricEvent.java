package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.MetricType;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MetricEvent(
        String serviceName,
        String metricName,
        MetricType metricType,
        Double value,
        Long timestampMs,
        Map<String, String> labels,
        String unit
) {}
