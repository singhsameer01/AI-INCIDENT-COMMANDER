package com.incidentcommander.telemetry.domain.service;

import com.incidentcommander.common.enums.LogSeverity;
import com.incidentcommander.common.enums.MetricType;
import com.incidentcommander.common.enums.SpanKind;
import com.incidentcommander.common.enums.TraceStatus;
import com.incidentcommander.telemetry.domain.model.NormalizedDeployment;
import com.incidentcommander.telemetry.domain.model.NormalizedKubernetesEvent;
import com.incidentcommander.telemetry.domain.model.NormalizedLog;
import com.incidentcommander.telemetry.domain.model.NormalizedMetric;
import com.incidentcommander.telemetry.domain.model.NormalizedTrace;
import com.incidentcommander.telemetry.presentation.dto.BatchLogIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.DeploymentWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.KubernetesEventWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.LogEntryDto;
import com.incidentcommander.telemetry.presentation.dto.MetricDataPointDto;
import com.incidentcommander.telemetry.presentation.dto.MetricIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.SpanDto;
import com.incidentcommander.telemetry.presentation.dto.TraceIngestionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.UUID;

/**
 * Domain service responsible for normalizing raw telemetry DTOs into
 * strongly-typed domain objects. Adds ingestion timestamp, resolves
 * enum values with safe defaults, and parses ISO-8601 / epoch-ms timestamps.
 */
@Service
public class TelemetryNormalizationService {

    private static final Logger log = LoggerFactory.getLogger(TelemetryNormalizationService.class);

    // -----------------------------------------------------------------------
    // Logs
    // -----------------------------------------------------------------------

    public Flux<NormalizedLog> normalizeLogs(BatchLogIngestionRequest request) {
        Instant ingestedAt = Instant.now();
        return Flux.fromIterable(request.logs())
                .map(dto -> normalizeLog(dto, ingestedAt));
    }

    private NormalizedLog normalizeLog(LogEntryDto dto, Instant ingestedAt) {
        Instant timestamp = parseTimestamp(dto.timestamp(), ingestedAt);
        String severity = resolveSeverity(dto.severity());

        String exceptionClass = null;
        String exceptionMessage = null;
        String stackTrace = null;
        if (dto.exception() != null) {
            exceptionClass = dto.exception().get("class");
            exceptionMessage = dto.exception().get("message");
            stackTrace = dto.exception().get("stackTrace");
        }

        return new NormalizedLog(
                UUID.randomUUID(),
                dto.serviceName(),
                timestamp,
                severity,
                dto.message(),
                dto.traceId(),
                dto.spanId(),
                exceptionClass,
                exceptionMessage,
                stackTrace,
                dto.metadata(),
                dto.host(),
                dto.namespace(),
                dto.pod(),
                ingestedAt
        );
    }

    // -----------------------------------------------------------------------
    // Metrics
    // -----------------------------------------------------------------------

    public Flux<NormalizedMetric> normalizeMetrics(MetricIngestionRequest request) {
        Instant ingestedAt = Instant.now();
        return Flux.fromIterable(request.metrics())
                .map(dto -> normalizeMetric(dto, ingestedAt));
    }

    private NormalizedMetric normalizeMetric(MetricDataPointDto dto, Instant ingestedAt) {
        Instant timestamp = dto.timestampMs() != null
                ? Instant.ofEpochMilli(dto.timestampMs())
                : ingestedAt;

        String metricType = resolveMetricType(dto.metricType());

        return new NormalizedMetric(
                dto.serviceName(),
                dto.metricName(),
                metricType,
                dto.value(),
                timestamp,
                dto.labels(),
                dto.unit(),
                ingestedAt
        );
    }

    // -----------------------------------------------------------------------
    // Traces
    // -----------------------------------------------------------------------

    public Flux<NormalizedTrace> normalizeTraces(TraceIngestionRequest request) {
        Instant ingestedAt = Instant.now();
        return Flux.fromIterable(request.spans())
                .map(dto -> normalizeSpan(dto, ingestedAt));
    }

    private NormalizedTrace normalizeSpan(SpanDto dto, Instant ingestedAt) {
        Instant startTime = parseTimestamp(dto.startTime(), ingestedAt);
        Instant endTime = parseTimestamp(dto.endTime(), ingestedAt);

        Long durationMs = dto.durationMs();
        if (durationMs == null && endTime != null && startTime != null) {
            durationMs = endTime.toEpochMilli() - startTime.toEpochMilli();
        }

        String status = resolveTraceStatus(dto.status());
        String kind = resolveSpanKind(dto.kind());

        return new NormalizedTrace(
                dto.traceId(),
                dto.spanId(),
                dto.parentSpanId(),
                dto.serviceName(),
                dto.operationName(),
                startTime,
                endTime,
                durationMs,
                status,
                dto.tags(),
                kind,
                ingestedAt
        );
    }

    // -----------------------------------------------------------------------
    // Deployments
    // -----------------------------------------------------------------------

    public Mono<NormalizedDeployment> normalizeDeployment(DeploymentWebhookRequest request) {
        return Mono.fromCallable(() -> {
            Instant ingestedAt = Instant.now();
            Instant deployedAt = parseTimestamp(request.deployedAt(), ingestedAt);

            return new NormalizedDeployment(
                    request.deploymentId(),
                    request.serviceName(),
                    request.version(),
                    request.namespace(),
                    deployedAt,
                    request.deployedBy(),
                    request.rollback(),
                    request.previousVersion(),
                    ingestedAt
            );
        });
    }

    // -----------------------------------------------------------------------
    // Kubernetes Events
    // -----------------------------------------------------------------------

    public Mono<NormalizedKubernetesEvent> normalizeKubernetesEvent(KubernetesEventWebhookRequest request) {
        return Mono.fromCallable(() -> {
            Instant ingestedAt = Instant.now();
            Instant firstTime = parseTimestamp(request.firstTime(), ingestedAt);
            Instant lastTime = parseTimestamp(request.lastTime(), ingestedAt);

            return new NormalizedKubernetesEvent(
                    request.namespace(),
                    request.kind(),
                    request.name(),
                    request.reason(),
                    request.message(),
                    request.type(),
                    firstTime,
                    lastTime,
                    request.count() != null ? request.count() : 1,
                    ingestedAt
            );
        });
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Parses an ISO-8601 timestamp string. Falls back to the provided default
     * if the string is null, blank, or unparseable.
     */
    private Instant parseTimestamp(String raw, Instant fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Instant.parse(raw);
        } catch (DateTimeParseException e) {
            // Attempt epoch-milliseconds as a fallback for numeric strings
            try {
                long epochMs = Long.parseLong(raw.trim());
                return Instant.ofEpochMilli(epochMs);
            } catch (NumberFormatException nfe) {
                log.warn("Unable to parse timestamp '{}', using fallback value", raw);
                return fallback;
            }
        }
    }

    /**
     * Resolves the severity string to a canonical LogSeverity name.
     * Defaults to INFO when the value is null, blank, or unknown.
     */
    private String resolveSeverity(String raw) {
        if (raw == null || raw.isBlank()) {
            return LogSeverity.INFO.name();
        }
        try {
            return LogSeverity.valueOf(raw.toUpperCase()).name();
        } catch (IllegalArgumentException e) {
            log.debug("Unknown log severity '{}', defaulting to INFO", raw);
            return LogSeverity.INFO.name();
        }
    }

    /**
     * Resolves the metric type string to a canonical MetricType name.
     * Defaults to GAUGE when the value is null, blank, or unknown.
     */
    private String resolveMetricType(String raw) {
        if (raw == null || raw.isBlank()) {
            return MetricType.GAUGE.name();
        }
        try {
            return MetricType.valueOf(raw.toUpperCase()).name();
        } catch (IllegalArgumentException e) {
            log.debug("Unknown metric type '{}', defaulting to GAUGE", raw);
            return MetricType.GAUGE.name();
        }
    }

    /**
     * Resolves the trace status string to a canonical TraceStatus name.
     * Defaults to OK when the value is null, blank, or unknown.
     */
    private String resolveTraceStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return TraceStatus.OK.name();
        }
        try {
            return TraceStatus.valueOf(raw.toUpperCase()).name();
        } catch (IllegalArgumentException e) {
            log.debug("Unknown trace status '{}', defaulting to OK", raw);
            return TraceStatus.OK.name();
        }
    }

    /**
     * Resolves the span kind string to a canonical SpanKind name.
     * Defaults to INTERNAL when the value is null, blank, or unknown.
     */
    private String resolveSpanKind(String raw) {
        if (raw == null || raw.isBlank()) {
            return SpanKind.INTERNAL.name();
        }
        try {
            return SpanKind.valueOf(raw.toUpperCase()).name();
        } catch (IllegalArgumentException e) {
            log.debug("Unknown span kind '{}', defaulting to INTERNAL", raw);
            return SpanKind.INTERNAL.name();
        }
    }
}
