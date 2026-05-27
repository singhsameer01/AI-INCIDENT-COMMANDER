package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when a pod has restarted more than 3 times, indicating a crash-loop situation.
 */
@Component
public class PodCrashLoopRule implements DetectionRule {

    private static final String METRIC_RESTART_COUNT = "restart_count";
    private static final double RESTART_THRESHOLD = 3.0;

    @Override
    public String getName() {
        return "PodCrashLoopRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        Double restartCount = context.metrics().get(METRIC_RESTART_COUNT);
        if (restartCount == null) {
            return Optional.empty();
        }
        if (restartCount > RESTART_THRESHOLD) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P1,
                    "Pod crash loop detected in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("Pod restart count %.0f exceeds threshold %.0f for service %s — crash loop suspected",
                            restartCount, RESTART_THRESHOLD, context.serviceName())
            ));
        }
        return Optional.empty();
    }
}
