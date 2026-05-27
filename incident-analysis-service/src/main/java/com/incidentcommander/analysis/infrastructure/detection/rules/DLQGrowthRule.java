package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when the Dead Letter Queue (DLQ) grows by more than 1 000 messages in the
 * observation window, indicating a high volume of unprocessable messages.
 */
@Component
public class DLQGrowthRule implements DetectionRule {

    private static final String METRIC_DLQ_DELTA = "dlq_size_delta";
    private static final double DLQ_DELTA_THRESHOLD = 1_000.0;

    @Override
    public String getName() {
        return "DLQGrowthRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        Double dlqDelta = context.metrics().get(METRIC_DLQ_DELTA);
        if (dlqDelta == null) {
            return Optional.empty();
        }
        if (dlqDelta > DLQ_DELTA_THRESHOLD) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P2,
                    "DLQ growth spike in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("DLQ grew by %.0f messages (threshold %.0f) for service %s",
                            dlqDelta, DLQ_DELTA_THRESHOLD, context.serviceName())
            ));
        }
        return Optional.empty();
    }
}
