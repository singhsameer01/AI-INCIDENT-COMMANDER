package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when the HTTP/application error rate exceeds 5 % over the observation window.
 */
@Component
public class ErrorSpikeRule implements DetectionRule {

    private static final double ERROR_RATE_THRESHOLD_PERCENT = 5.0;

    @Override
    public String getName() {
        return "ErrorSpikeRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        if (context.totalCount() == 0) {
            return Optional.empty();
        }
        double errorRate = (double) context.errorCount() / context.totalCount() * 100;
        if (errorRate > ERROR_RATE_THRESHOLD_PERCENT) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P1,
                    "Error spike detected in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("Error rate %.1f%% exceeds %.0f%% threshold in service %s",
                            errorRate, ERROR_RATE_THRESHOLD_PERCENT, context.serviceName())
            ));
        }
        return Optional.empty();
    }
}
