package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.LogSeverity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LogEvent(
        UUID id,
        String serviceName,
        Instant timestamp,
        LogSeverity severity,
        String message,
        String traceId,
        String spanId,
        ExceptionInfo exception,
        Map<String, String> metadata,
        String host,
        String namespace,
        String pod
) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ExceptionInfo(
            String className,
            String message,
            String stackTrace
    ) {}
}
