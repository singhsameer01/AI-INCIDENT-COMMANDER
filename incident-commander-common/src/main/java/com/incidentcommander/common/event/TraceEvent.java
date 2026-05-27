package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.SpanKind;
import com.incidentcommander.common.enums.TraceStatus;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TraceEvent(
        String traceId,
        String spanId,
        String parentSpanId,
        String serviceName,
        String operationName,
        Instant startTime,
        Instant endTime,
        Long durationMs,
        TraceStatus status,
        Map<String, String> tags,
        SpanKind kind
) {}
