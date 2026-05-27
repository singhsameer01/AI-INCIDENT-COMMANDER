package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when 3 or more services are simultaneously affected, indicating a
 * cascading failure that requires immediate P0 response.
 */
@Component
public class CascadingFailureRule implements DetectionRule {

    private static final String METRIC_AFFECTED_SERVICES_COUNT = "affected_services_count";
    private static final double CASCADING_THRESHOLD = 3.0;

    @Override
    public String getName() {
        return "CascadingFailureRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        Double affectedCount = context.metrics().get(METRIC_AFFECTED_SERVICES_COUNT);
        if (affectedCount == null) {
            return Optional.empty();
        }
        if (affectedCount >= CASCADING_THRESHOLD) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P0,
                    "Cascading failure detected — " + affectedCount.intValue() + " services affected",
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("%.0f services are experiencing failures simultaneously — cascading failure likely",
                            affectedCount)
            ));
        }
        return Optional.empty();
    }
}
