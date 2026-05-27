package com.incidentcommander.telemetry.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NormalizedLog(
        UUID id,
        String serviceName,
        Instant timestamp,
        String severity,
        String message,
        String traceId,
        String spanId,
        String exceptionClass,
        String exceptionMessage,
        String stackTrace,
        Map<String, String> metadata,
        String host,
        String namespace,
        String pod,
        Instant ingestedAt
) {}
