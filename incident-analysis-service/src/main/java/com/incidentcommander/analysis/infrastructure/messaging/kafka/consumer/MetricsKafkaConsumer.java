package com.incidentcommander.analysis.infrastructure.messaging.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.analysis.application.port.in.CreateIncidentUseCase;
import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.RuleBasedDetectionEngine;
import com.incidentcommander.common.event.MetricEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kafka consumer for the {@code metrics.raw} topic.
 *
 * <p>Builds a {@link DetectionContext} from individual metric events and runs
 * detection rules that operate on metric values (e.g. connection pool, DLQ size,
 * consumer lag).</p>
 */
@Component
public class MetricsKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(MetricsKafkaConsumer.class);

    private final ObjectMapper objectMapper;
    private final RuleBasedDetectionEngine detectionEngine;
    private final CreateIncidentUseCase createIncidentUseCase;

    public MetricsKafkaConsumer(ObjectMapper objectMapper,
                                 RuleBasedDetectionEngine detectionEngine,
                                 CreateIncidentUseCase createIncidentUseCase) {
        this.objectMapper = objectMapper;
        this.detectionEngine = detectionEngine;
        this.createIncidentUseCase = createIncidentUseCase;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).METRICS_RAW}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            MetricEvent metricEvent = objectMapper.readValue(record.value(), MetricEvent.class);
            processMetricEvent(metricEvent);
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process metric record at offset {}: {}",
                    record.offset(), ex.getMessage(), ex);
            acknowledgment.acknowledge();
        }
    }

    private void processMetricEvent(MetricEvent event) {
        if (event.serviceName() == null || event.metricName() == null || event.value() == null) {
            return;
        }

        Map<String, Double> metrics = new HashMap<>();
        metrics.put(event.metricName(), event.value());

        Instant now = Instant.now();
        long timestampMs = event.timestampMs() != null ? event.timestampMs() : now.toEpochMilli();
        Instant windowEnd = Instant.ofEpochMilli(timestampMs);
        Instant windowStart = windowEnd.minusSeconds(120);

        DetectionContext context = new DetectionContext(
                event.serviceName(),
                windowStart,
                windowEnd,
                metrics,
                0L,
                1L,
                List.of(),
                null
        );

        detectionEngine.evaluate(context).ifPresent(result ->
                createIncidentUseCase.create(result)
                        .subscribe(
                                incident -> log.info("Incident {} created from metrics rule {}",
                                        incident.getId(), result.ruleName()),
                                ex -> log.error("Failed to create incident from metrics consumer: {}",
                                        ex.getMessage(), ex)
                        )
        );
    }
}
