package com.incidentcommander.telemetry.application.service;

import com.incidentcommander.telemetry.application.port.in.IngestDeploymentsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestKubernetesEventsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestLogsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestMetricsUseCase;
import com.incidentcommander.telemetry.application.port.in.IngestTracesUseCase;
import com.incidentcommander.telemetry.application.port.out.TelemetryPublisherPort;
import com.incidentcommander.telemetry.domain.service.TelemetryNormalizationService;
import com.incidentcommander.telemetry.presentation.dto.BatchLogIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.DeploymentWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import com.incidentcommander.telemetry.presentation.dto.KubernetesEventWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.MetricIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.TraceIngestionRequest;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Central application service that implements all five telemetry ingestion use cases.
 *
 * <p>Each method follows the same pipeline:
 * <ol>
 *   <li>Normalize the raw request DTO(s) via {@link TelemetryNormalizationService}.</li>
 *   <li>Publish every normalized record via {@link TelemetryPublisherPort}.</li>
 *   <li>Increment the appropriate Micrometer counter.</li>
 *   <li>Return an {@link IngestionResponse} with the accepted count.</li>
 * </ol>
 */
@Service
public class TelemetryIngestionService
        implements IngestLogsUseCase,
                   IngestMetricsUseCase,
                   IngestTracesUseCase,
                   IngestDeploymentsUseCase,
                   IngestKubernetesEventsUseCase {

    private static final Logger log = LoggerFactory.getLogger(TelemetryIngestionService.class);

    private static final String COUNTER_NAME = "telemetry.ingestion.total";
    private static final String TAG_TYPE     = "type";

    private final TelemetryNormalizationService normalizationService;
    private final TelemetryPublisherPort        publisherPort;
    private final Counter                       logCounter;
    private final Counter                       metricCounter;
    private final Counter                       traceCounter;
    private final Counter                       deploymentCounter;
    private final Counter                       k8sEventCounter;

    public TelemetryIngestionService(
            TelemetryNormalizationService normalizationService,
            TelemetryPublisherPort publisherPort,
            MeterRegistry meterRegistry) {

        this.normalizationService = normalizationService;
        this.publisherPort        = publisherPort;

        this.logCounter        = buildCounter(meterRegistry, "LOG");
        this.metricCounter     = buildCounter(meterRegistry, "METRIC");
        this.traceCounter      = buildCounter(meterRegistry, "TRACE");
        this.deploymentCounter = buildCounter(meterRegistry, "DEPLOYMENT");
        this.k8sEventCounter   = buildCounter(meterRegistry, "K8S_EVENT");
    }

    // -----------------------------------------------------------------------
    // IngestLogsUseCase
    // -----------------------------------------------------------------------

    @Override
    public Mono<IngestionResponse> ingestLogs(BatchLogIngestionRequest request, String correlationId) {
        log.debug("Ingesting log batch of {} entries, correlationId={}", request.logs().size(), correlationId);

        AtomicInteger publishedCount = new AtomicInteger(0);

        return normalizationService.normalizeLogs(request)
                .flatMap(normalizedLog -> publisherPort.publishLog(normalizedLog)
                        .doOnSuccess(v -> publishedCount.incrementAndGet())
                        .doOnError(e -> log.error("Failed to publish log for service={}, correlationId={}",
                                normalizedLog.serviceName(), correlationId, e)))
                .then(Mono.fromCallable(() -> {
                    int count = publishedCount.get();
                    logCounter.increment(count);
                    log.info("Log ingestion complete: published={}, correlationId={}", count, correlationId);
                    return new IngestionResponse(true, count, correlationId, Instant.now());
                }));
    }

    // -----------------------------------------------------------------------
    // IngestMetricsUseCase
    // -----------------------------------------------------------------------

    @Override
    public Mono<IngestionResponse> ingestMetrics(MetricIngestionRequest request, String correlationId) {
        log.debug("Ingesting metric batch of {} points, correlationId={}", request.metrics().size(), correlationId);

        AtomicInteger publishedCount = new AtomicInteger(0);

        return normalizationService.normalizeMetrics(request)
                .flatMap(normalizedMetric -> publisherPort.publishMetric(normalizedMetric)
                        .doOnSuccess(v -> publishedCount.incrementAndGet())
                        .doOnError(e -> log.error("Failed to publish metric={} for service={}, correlationId={}",
                                normalizedMetric.metricName(), normalizedMetric.serviceName(), correlationId, e)))
                .then(Mono.fromCallable(() -> {
                    int count = publishedCount.get();
                    metricCounter.increment(count);
                    log.info("Metric ingestion complete: published={}, correlationId={}", count, correlationId);
                    return new IngestionResponse(true, count, correlationId, Instant.now());
                }));
    }

    // -----------------------------------------------------------------------
    // IngestTracesUseCase
    // -----------------------------------------------------------------------

    @Override
    public Mono<IngestionResponse> ingestTraces(TraceIngestionRequest request, String correlationId) {
        log.debug("Ingesting trace batch of {} spans, correlationId={}", request.spans().size(), correlationId);

        AtomicInteger publishedCount = new AtomicInteger(0);

        return normalizationService.normalizeTraces(request)
                .flatMap(normalizedTrace -> publisherPort.publishTrace(normalizedTrace)
                        .doOnSuccess(v -> publishedCount.incrementAndGet())
                        .doOnError(e -> log.error("Failed to publish span traceId={} spanId={}, correlationId={}",
                                normalizedTrace.traceId(), normalizedTrace.spanId(), correlationId, e)))
                .then(Mono.fromCallable(() -> {
                    int count = publishedCount.get();
                    traceCounter.increment(count);
                    log.info("Trace ingestion complete: published={}, correlationId={}", count, correlationId);
                    return new IngestionResponse(true, count, correlationId, Instant.now());
                }));
    }

    // -----------------------------------------------------------------------
    // IngestDeploymentsUseCase
    // -----------------------------------------------------------------------

    @Override
    public Mono<IngestionResponse> ingestDeployment(DeploymentWebhookRequest request, String correlationId) {
        log.debug("Ingesting deployment event deploymentId={}, correlationId={}", request.deploymentId(), correlationId);

        return normalizationService.normalizeDeployment(request)
                .flatMap(normalizedDeployment -> publisherPort.publishDeployment(normalizedDeployment)
                        .doOnSuccess(v -> log.info("Deployment event published: service={}, version={}, correlationId={}",
                                normalizedDeployment.serviceName(), normalizedDeployment.version(), correlationId))
                        .doOnError(e -> log.error("Failed to publish deployment deploymentId={}, correlationId={}",
                                normalizedDeployment.deploymentId(), correlationId, e))
                        .thenReturn(normalizedDeployment))
                .map(normalizedDeployment -> {
                    deploymentCounter.increment();
                    return new IngestionResponse(true, 1, correlationId, Instant.now());
                });
    }

    // -----------------------------------------------------------------------
    // IngestKubernetesEventsUseCase
    // -----------------------------------------------------------------------

    @Override
    public Mono<IngestionResponse> ingestKubernetesEvents(KubernetesEventWebhookRequest request, String correlationId) {
        log.debug("Ingesting Kubernetes event namespace={} kind={} name={}, correlationId={}",
                request.namespace(), request.kind(), request.name(), correlationId);

        return normalizationService.normalizeKubernetesEvent(request)
                .flatMap(normalizedEvent -> publisherPort.publishKubernetesEvent(normalizedEvent)
                        .doOnSuccess(v -> log.info("Kubernetes event published: namespace={} kind={} name={}, correlationId={}",
                                normalizedEvent.namespace(), normalizedEvent.kind(), normalizedEvent.name(), correlationId))
                        .doOnError(e -> log.error("Failed to publish kubernetes event namespace={} name={}, correlationId={}",
                                normalizedEvent.namespace(), normalizedEvent.name(), correlationId, e))
                        .thenReturn(normalizedEvent))
                .map(normalizedEvent -> {
                    k8sEventCounter.increment();
                    return new IngestionResponse(true, 1, correlationId, Instant.now());
                });
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private Counter buildCounter(MeterRegistry registry, String type) {
        return Counter.builder(COUNTER_NAME)
                .tag(TAG_TYPE, type)
                .description("Total number of telemetry items ingested by type")
                .register(registry);
    }
}
