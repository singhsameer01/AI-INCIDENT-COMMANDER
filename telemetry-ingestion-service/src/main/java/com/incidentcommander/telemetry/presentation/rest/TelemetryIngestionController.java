package com.incidentcommander.telemetry.presentation.rest;

import com.incidentcommander.telemetry.application.port.in.IngestDeploymentsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestKubernetesEventsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestLogsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestMetricsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestTracesUseCase;
import com.incidentcommander.telemetry.presentation.dto.BatchLogIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.DeploymentWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import com.incidentcommander.telemetry.presentation.dto.KubernetesEventWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.MetricIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.TraceIngestionRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * REST controller that exposes ingestion endpoints for all telemetry signal types.
 *
 * <p>All endpoints:
 * <ul>
 *   <li>Accept JSON via {@code POST}.</li>
 *   <li>Validate the request body with Bean Validation ({@code @Valid}).</li>
 *   <li>Extract the optional {@code X-Correlation-ID} header (or generate one).</li>
 *   <li>Return {@code 202 Accepted} with an {@link IngestionResponse} body.</li>
 * </ul>
 */
@Tag(name = "Telemetry Ingestion", description = "Ingest logs, metrics, traces, deployments, Kubernetes events")
@RestController
@RequestMapping("/ingest")
@Validated
public class TelemetryIngestionController {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    private final IngestLogsUseCase           ingestLogsUseCase;
    private final IngestMetricsUseCase        ingestMetricsUseCase;
    private final IngestTracesUseCase         ingestTracesUseCase;
    private final IngestDeploymentsUseCase    ingestDeploymentsUseCase;
    private final IngestKubernetesEventsUseCase ingestKubernetesEventsUseCase;

    public TelemetryIngestionController(
            IngestLogsUseCase ingestLogsUseCase,
            IngestMetricsUseCase ingestMetricsUseCase,
            IngestTracesUseCase ingestTracesUseCase,
            IngestDeploymentsUseCase ingestDeploymentsUseCase,
            IngestKubernetesEventsUseCase ingestKubernetesEventsUseCase) {

        this.ingestLogsUseCase            = ingestLogsUseCase;
        this.ingestMetricsUseCase         = ingestMetricsUseCase;
        this.ingestTracesUseCase          = ingestTracesUseCase;
        this.ingestDeploymentsUseCase     = ingestDeploymentsUseCase;
        this.ingestKubernetesEventsUseCase = ingestKubernetesEventsUseCase;
    }

    // -----------------------------------------------------------------------
    // POST /ingest/logs
    // -----------------------------------------------------------------------

    /**
     * Accepts a batch of log entries.
     *
     * @param request       validated batch; 1–1 000 entries
     * @param correlationId optional client correlation header
     * @param exchange      WebFlux exchange (used for fallback correlation id)
     * @return 202 Accepted with ingestion summary
     */
    @Operation(summary = "Ingest log batch")
    @PostMapping("/logs")
    public Mono<ResponseEntity<IngestionResponse>> ingestLogs(
            @RequestBody @Valid BatchLogIngestionRequest request,
            @RequestHeader(value = CORRELATION_ID_HEADER, required = false) String correlationId,
            ServerWebExchange exchange) {

        String cid = resolveCorrelationId(correlationId);
        return ingestLogsUseCase.ingestLogs(request, cid)
                .map(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    // -----------------------------------------------------------------------
    // POST /ingest/metrics
    // -----------------------------------------------------------------------

    /**
     * Accepts a batch of metric data points.
     *
     * @param request       validated metric batch
     * @param correlationId optional client correlation header
     * @param exchange      WebFlux exchange (used for fallback correlation id)
     * @return 202 Accepted with ingestion summary
     */
    @Operation(summary = "Ingest metrics")
    @PostMapping("/metrics")
    public Mono<ResponseEntity<IngestionResponse>> ingestMetrics(
            @RequestBody @Valid MetricIngestionRequest request,
            @RequestHeader(value = CORRELATION_ID_HEADER, required = false) String correlationId,
            ServerWebExchange exchange) {

        String cid = resolveCorrelationId(correlationId);
        return ingestMetricsUseCase.ingestMetrics(request, cid)
                .map(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    // -----------------------------------------------------------------------
    // POST /ingest/traces
    // -----------------------------------------------------------------------

    /**
     * Accepts a batch of distributed trace spans.
     *
     * @param request       validated trace batch
     * @param correlationId optional client correlation header
     * @param exchange      WebFlux exchange (used for fallback correlation id)
     * @return 202 Accepted with ingestion summary
     */
    @Operation(summary = "Ingest distributed traces")
    @PostMapping("/traces")
    public Mono<ResponseEntity<IngestionResponse>> ingestTraces(
            @RequestBody @Valid TraceIngestionRequest request,
            @RequestHeader(value = CORRELATION_ID_HEADER, required = false) String correlationId,
            ServerWebExchange exchange) {

        String cid = resolveCorrelationId(correlationId);
        return ingestTracesUseCase.ingestTraces(request, cid)
                .map(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    // -----------------------------------------------------------------------
    // POST /ingest/deployments
    // -----------------------------------------------------------------------

    /**
     * Accepts a deployment event webhook payload.
     *
     * @param request       validated deployment webhook payload
     * @param correlationId optional client correlation header
     * @param exchange      WebFlux exchange (used for fallback correlation id)
     * @return 202 Accepted with ingestion summary
     */
    @Operation(summary = "Ingest deployment event")
    @PostMapping("/deployments")
    public Mono<ResponseEntity<IngestionResponse>> ingestDeployment(
            @RequestBody @Valid DeploymentWebhookRequest request,
            @RequestHeader(value = CORRELATION_ID_HEADER, required = false) String correlationId,
            ServerWebExchange exchange) {

        String cid = resolveCorrelationId(correlationId);
        return ingestDeploymentsUseCase.ingestDeployment(request, cid)
                .map(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    // -----------------------------------------------------------------------
    // POST /ingest/kubernetes
    // -----------------------------------------------------------------------

    /**
     * Accepts a Kubernetes cluster event webhook payload.
     *
     * @param request       validated Kubernetes event payload
     * @param correlationId optional client correlation header
     * @param exchange      WebFlux exchange (used for fallback correlation id)
     * @return 202 Accepted with ingestion summary
     */
    @Operation(summary = "Ingest Kubernetes event")
    @PostMapping("/kubernetes")
    public Mono<ResponseEntity<IngestionResponse>> ingestKubernetesEvent(
            @RequestBody @Valid KubernetesEventWebhookRequest request,
            @RequestHeader(value = CORRELATION_ID_HEADER, required = false) String correlationId,
            ServerWebExchange exchange) {

        String cid = resolveCorrelationId(correlationId);
        return ingestKubernetesEventsUseCase.ingestKubernetesEvents(request, cid)
                .map(response -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response));
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Returns the supplied correlationId if non-null and non-blank;
     * otherwise generates a new UUID-based identifier.
     */
    private String resolveCorrelationId(String correlationId) {
        return (correlationId != null && !correlationId.isBlank())
                ? correlationId
                : UUID.randomUUID().toString();
    }
}
