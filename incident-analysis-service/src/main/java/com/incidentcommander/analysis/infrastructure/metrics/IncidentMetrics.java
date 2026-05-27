package com.incidentcommander.analysis.infrastructure.metrics;

import io.micrometer.core.instrument.*;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class IncidentMetrics {
    private final Counter incidentsCreated;
    private final Counter incidentsResolved;
    private final AtomicLong activeIncidents;
    private final Counter detectionRuleFired;
    private final Timer incidentDetectionLatency;

    public IncidentMetrics(MeterRegistry registry) {
        this.incidentsCreated = Counter.builder("incidents.total")
                .tag("action", "created").description("Total incidents created")
                .register(registry);
        this.incidentsResolved = Counter.builder("incidents.total")
                .tag("action", "resolved").register(registry);
        this.activeIncidents = new AtomicLong(0);
        Gauge.builder("incidents.active", activeIncidents, AtomicLong::get)
                .description("Currently active incidents").register(registry);
        this.detectionRuleFired = Counter.builder("incidents.detection.rule.fired")
                .description("Detection rules that triggered an incident").register(registry);
        this.incidentDetectionLatency = Timer.builder("incidents.detection.latency")
                .description("Time from telemetry arrival to incident creation")
                .register(registry);
    }

    public void incidentCreated() { incidentsCreated.increment(); activeIncidents.incrementAndGet(); }
    public void incidentResolved() { incidentsResolved.increment(); activeIncidents.decrementAndGet(); }
    public void ruleTriggered() { detectionRuleFired.increment(); }
    public Timer getDetectionLatency() { return incidentDetectionLatency; }
}
