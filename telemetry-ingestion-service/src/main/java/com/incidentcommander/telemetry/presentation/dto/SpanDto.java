package com.incidentcommander.telemetry.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Represents a single distributed tracing span. Time fields accept ISO-8601 strings
 * or epoch-milliseconds. {@code durationMs} is computed from start/end when absent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SpanDto(
        String traceId,
        String spanId,
        String parentSpanId,
        String serviceName,
        String operationName,
        String startTime,
        String endTime,
        Long durationMs,
        String status,
        Map<String, String> tags,
        String kind
) {}
