package com.incidentcommander.telemetry.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NormalizedTrace(
        String traceId,
        String spanId,
        String parentSpanId,
        String serviceName,
        String operationName,
        Instant startTime,
        Instant endTime,
        Long durationMs,
        String status,
        Map<String, String> tags,
        String kind,
        Instant ingestedAt
) {}
