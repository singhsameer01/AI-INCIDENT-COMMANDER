package com.incidentcommander.telemetry.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class IngestionMetrics {
    private final Counter logsIngested;
    private final Counter metricsIngested;
    private final Counter tracesIngested;
    private final Counter deploymentsIngested;
    private final Counter k8sEventsIngested;
    private final Timer ingestionTimer;

    public IngestionMetrics(MeterRegistry registry) {
        this.logsIngested = Counter.builder("ingestion.throughput")
                .tag("type", "LOG").description("Total log entries ingested")
                .register(registry);
        this.metricsIngested = Counter.builder("ingestion.throughput")
                .tag("type", "METRIC").register(registry);
        this.tracesIngested = Counter.builder("ingestion.throughput")
                .tag("type", "TRACE").register(registry);
        this.deploymentsIngested = Counter.builder("ingestion.throughput")
                .tag("type", "DEPLOYMENT").register(registry);
        this.k8sEventsIngested = Counter.builder("ingestion.throughput")
                .tag("type", "K8S_EVENT").register(registry);
        this.ingestionTimer = Timer.builder("ingestion.processing.duration")
                .description("Time to process and publish telemetry")
                .register(registry);
    }

    public void incrementLogs(double count) { logsIngested.increment(count); }
    public void incrementMetrics() { metricsIngested.increment(); }
    public void incrementTraces() { tracesIngested.increment(); }
    public void incrementDeployments() { deploymentsIngested.increment(); }
    public void incrementK8sEvents() { k8sEventsIngested.increment(); }
    public Timer getIngestionTimer() { return ingestionTimer; }
}
