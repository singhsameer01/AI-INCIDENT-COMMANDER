package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when the database connection pool utilisation exceeds 90 %, indicating
 * imminent connection exhaustion and potential cascading failures.
 */
@Component
public class DBConnectionSaturationRule implements DetectionRule {

    private static final String METRIC_POOL_USAGE = "connection_pool_usage";
    private static final double SATURATION_THRESHOLD = 90.0;

    @Override
    public String getName() {
        return "DBConnectionSaturationRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        Double poolUsage = context.metrics().get(METRIC_POOL_USAGE);
        if (poolUsage == null) {
            return Optional.empty();
        }
        if (poolUsage > SATURATION_THRESHOLD) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P0,
                    "DB connection pool saturation in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("DB connection pool usage %.1f%% exceeds threshold %.0f%% for service %s",
                            poolUsage, SATURATION_THRESHOLD, context.serviceName())
            ));
        }
        return Optional.empty();
    }
}
