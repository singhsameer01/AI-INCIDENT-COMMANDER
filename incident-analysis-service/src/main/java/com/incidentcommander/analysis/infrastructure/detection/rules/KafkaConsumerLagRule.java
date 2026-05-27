package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when a Kafka consumer group lag exceeds 100 000 messages, indicating
 * the consumer is falling significantly behind producers.
 */
@Component
public class KafkaConsumerLagRule implements DetectionRule {

    private static final String METRIC_CONSUMER_LAG = "consumer_lag";
    private static final double LAG_THRESHOLD = 100_000.0;

    @Override
    public String getName() {
        return "KafkaConsumerLagRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        Double lag = context.metrics().get(METRIC_CONSUMER_LAG);
        if (lag == null) {
            return Optional.empty();
        }
        if (lag > LAG_THRESHOLD) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P2,
                    "Kafka consumer lag critical in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("Consumer lag %.0f exceeds threshold %.0f for service %s",
                            lag, LAG_THRESHOLD, context.serviceName())
            ));
        }
        return Optional.empty();
    }
}
