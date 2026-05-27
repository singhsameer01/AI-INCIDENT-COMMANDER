package com.incidentcommander.telemetry.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Represents a single raw log entry received from a producing service.
 * The {@code timestamp} field accepts an ISO-8601 string or epoch-milliseconds.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record LogEntryDto(
        String serviceName,
        String timestamp,
        String severity,
        String message,
        String traceId,
        String spanId,
        Map<String, String> exception,
        Map<String, String> metadata,
        String host,
        String namespace,
        String pod
) {}
