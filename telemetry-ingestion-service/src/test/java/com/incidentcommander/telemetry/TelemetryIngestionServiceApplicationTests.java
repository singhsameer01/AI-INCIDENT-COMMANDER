package com.incidentcommander.telemetry;

import com.incidentcommander.telemetry.application.port.out.TelemetryPublisherPort;
import com.incidentcommander.telemetry.domain.model.NormalizedDeployment;
import com.incidentcommander.telemetry.domain.model.NormalizedKubernetesEvent;
import com.incidentcommander.telemetry.domain.model.NormalizedLog;
import com.incidentcommander.telemetry.domain.model.NormalizedMetric;
import com.incidentcommander.telemetry.domain.model.NormalizedTrace;
import com.incidentcommander.telemetry.domain.service.TelemetryNormalizationService;
import com.incidentcommander.telemetry.presentation.dto.BatchLogIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.DeploymentWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.KubernetesEventWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.LogEntryDto;
import com.incidentcommander.telemetry.presentation.dto.MetricDataPointDto;
import com.incidentcommander.telemetry.presentation.dto.MetricIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.SpanDto;
import com.incidentcommander.telemetry.presentation.dto.TraceIngestionRequest;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the telemetry ingestion service application layer.
 * Kafka and Spring context are intentionally excluded to keep the suite fast.
 */
@ExtendWith(MockitoExtension.class)
class TelemetryIngestionServiceApplicationTests {

    @Mock
    private TelemetryPublisherPort publisherPort;

    private TelemetryNormalizationService normalizationService;
    private com.incidentcommander.telemetry.application.service.TelemetryIngestionService ingestionService;

    @BeforeEach
    void setUp() {
        normalizationService = new TelemetryNormalizationService();
        ingestionService = new com.incidentcommander.telemetry.application.service.TelemetryIngestionService(
                normalizationService, publisherPort, new SimpleMeterRegistry());
    }

    // -----------------------------------------------------------------------
    // Log ingestion
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("ingestLogs publishes each entry and returns accepted count")
    void ingestLogs_publishesAllEntries() {
        when(publisherPort.publishLog(any(NormalizedLog.class))).thenReturn(Mono.empty());

        LogEntryDto entry1 = new LogEntryDto("svc-a", Instant.now().toString(), "ERROR",
                "Something broke", null, null, null, null, "host1", "default", "pod-1");
        LogEntryDto entry2 = new LogEntryDto("svc-b", null, "WARN",
                "High memory", null, null, null, Map.of("env", "prod"), null, null, null);

        BatchLogIngestionRequest request = new BatchLogIngestionRequest(List.of(entry1, entry2));

        StepVerifier.create(ingestionService.ingestLogs(request, "corr-001"))
                .assertNext(response -> {
                    assertThat(response.accepted()).isTrue();
                    assertThat(response.count()).isEqualTo(2);
                    assertThat(response.correlationId()).isEqualTo("corr-001");
                    assertThat(response.processedAt()).isNotNull();
                })
                .verifyComplete();

        verify(publisherPort, times(2)).publishLog(any(NormalizedLog.class));
    }

    @Test
    @DisplayName("ingestLogs uses INFO as default severity for unknown values")
    void ingestLogs_defaultsToInfoSeverity() {
        when(publisherPort.publishLog(any(NormalizedLog.class))).thenReturn(Mono.empty());

        LogEntryDto entry = new LogEntryDto("svc-a", null, "UNKNOWN_LEVEL",
                "msg", null, null, null, null, null, null, null);
        BatchLogIngestionRequest request = new BatchLogIngestionRequest(List.of(entry));

        StepVerifier.create(normalizationService.normalizeLogs(request))
                .assertNext(normalized -> assertThat(normalized.severity()).isEqualTo("INFO"))
                .verifyComplete();
    }

    // -----------------------------------------------------------------------
    // Metric ingestion
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("ingestMetrics publishes each data point and returns accepted count")
    void ingestMetrics_publishesAllDataPoints() {
        when(publisherPort.publishMetric(any(NormalizedMetric.class))).thenReturn(Mono.empty());

        MetricDataPointDto dp = new MetricDataPointDto("svc-a", "http.requests", "COUNTER",
                42.0, System.currentTimeMillis(), Map.of("method", "GET"), "requests");
        MetricIngestionRequest request = new MetricIngestionRequest(List.of(dp));

        StepVerifier.create(ingestionService.ingestMetrics(request, "corr-002"))
                .assertNext(response -> {
                    assertThat(response.accepted()).isTrue();
                    assertThat(response.count()).isEqualTo(1);
                    assertThat(response.correlationId()).isEqualTo("corr-002");
                })
                .verifyComplete();

        verify(publisherPort, times(1)).publishMetric(any(NormalizedMetric.class));
    }

    // -----------------------------------------------------------------------
    // Trace ingestion
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("ingestTraces computes durationMs when absent")
    void ingestTraces_computesDuration() {
        Instant start = Instant.now().minusMillis(500);
        Instant end = Instant.now();

        SpanDto span = new SpanDto("trace-1", "span-1", null, "svc-a", "GET /api",
                start.toString(), end.toString(), null, "OK", null, "SERVER");

        TraceIngestionRequest request = new TraceIngestionRequest(List.of(span));

        StepVerifier.create(normalizationService.normalizeTraces(request))
                .assertNext(normalized -> {
                    assertThat(normalized.durationMs()).isNotNull();
                    assertThat(normalized.durationMs()).isGreaterThanOrEqualTo(400L);
                })
                .verifyComplete();
    }

    // -----------------------------------------------------------------------
    // Deployment ingestion
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("ingestDeployment publishes event and returns count=1")
    void ingestDeployment_publishesEvent() {
        when(publisherPort.publishDeployment(any(NormalizedDeployment.class))).thenReturn(Mono.empty());

        DeploymentWebhookRequest request = new DeploymentWebhookRequest(
                "deploy-123", "svc-a", "2.1.0", "production",
                Instant.now().toString(), "ci-bot", false, "2.0.0");

        StepVerifier.create(ingestionService.ingestDeployment(request, "corr-003"))
                .assertNext(response -> {
                    assertThat(response.accepted()).isTrue();
                    assertThat(response.count()).isEqualTo(1);
                })
                .verifyComplete();

        verify(publisherPort, times(1)).publishDeployment(any(NormalizedDeployment.class));
    }

    // -----------------------------------------------------------------------
    // Kubernetes event ingestion
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("ingestKubernetesEvents publishes event and returns count=1")
    void ingestKubernetesEvents_publishesEvent() {
        when(publisherPort.publishKubernetesEvent(any(NormalizedKubernetesEvent.class))).thenReturn(Mono.empty());

        KubernetesEventWebhookRequest request = new KubernetesEventWebhookRequest(
                "production", "Pod", "my-pod-abc123", "OOMKilled",
                "Container exceeded memory limit", "Warning",
                Instant.now().toString(), Instant.now().toString(), 3);

        StepVerifier.create(ingestionService.ingestKubernetesEvents(request, "corr-004"))
                .assertNext(response -> {
                    assertThat(response.accepted()).isTrue();
                    assertThat(response.count()).isEqualTo(1);
                    assertThat(response.correlationId()).isEqualTo("corr-004");
                })
                .verifyComplete();

        verify(publisherPort, times(1)).publishKubernetesEvent(any(NormalizedKubernetesEvent.class));
    }

    // -----------------------------------------------------------------------
    // Normalization edge cases
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("Normalization uses ingestedAt as fallback for null timestamps")
    void normalization_usesIngestedAtForNullTimestamp() {
        LogEntryDto entry = new LogEntryDto("svc-a", null, "INFO",
                "msg", null, null, null, null, null, null, null);
        BatchLogIngestionRequest request = new BatchLogIngestionRequest(List.of(entry));

        StepVerifier.create(normalizationService.normalizeLogs(request))
                .assertNext(normalized -> {
                    assertThat(normalized.timestamp()).isNotNull();
                    assertThat(normalized.ingestedAt()).isNotNull();
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Normalization defaults count to 1 when Kubernetes event count is null")
    void normalization_defaultsK8sEventCountToOne() {
        KubernetesEventWebhookRequest request = new KubernetesEventWebhookRequest(
                "kube-system", "Node", "node-1", "NotReady",
                "Node is not ready", "Warning", null, null, null);

        StepVerifier.create(normalizationService.normalizeKubernetesEvent(request))
                .assertNext(normalized -> assertThat(normalized.count()).isEqualTo(1))
                .verifyComplete();
    }
}
