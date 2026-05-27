package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when the p99 latency is more than 2x the baseline latency.
 */
@Component
public class LatencyAnomalyRule implements DetectionRule {

    private static final String METRIC_P99_LATENCY = "p99_latency";
    private static final String METRIC_BASELINE_LATENCY = "baseline_latency";
    private static final double ANOMALY_MULTIPLIER = 2.0;

    @Override
    public String getName() {
        return "LatencyAnomalyRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        Double p99 = context.metrics().get(METRIC_P99_LATENCY);
        Double baseline = context.metrics().get(METRIC_BASELINE_LATENCY);

        if (p99 == null || baseline == null || baseline <= 0) {
            return Optional.empty();
        }

        if (p99 > ANOMALY_MULTIPLIER * baseline) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P1,
                    "Latency anomaly detected in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("p99 latency %.1f ms is %.1fx the baseline %.1f ms for service %s",
                            p99, p99 / baseline, baseline, context.serviceName())
            ));
        }
        return Optional.empty();
    }
}
