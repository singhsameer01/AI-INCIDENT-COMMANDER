package com.incidentcommander.analysis.infrastructure.messaging.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.analysis.application.port.in.CreateIncidentUseCase;
import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.RuleBasedDetectionEngine;
import com.incidentcommander.common.enums.TraceStatus;
import com.incidentcommander.common.event.TraceEvent;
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
 * Kafka consumer for the {@code traces.raw} topic.
 *
 * <p>Extracts latency metrics from distributed trace spans and feeds them into
 * detection rules such as {@code LatencyAnomalyRule}.</p>
 */
@Component
public class TracesKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(TracesKafkaConsumer.class);

    private final ObjectMapper objectMapper;
    private final RuleBasedDetectionEngine detectionEngine;
    private final CreateIncidentUseCase createIncidentUseCase;

    public TracesKafkaConsumer(ObjectMapper objectMapper,
                                RuleBasedDetectionEngine detectionEngine,
                                CreateIncidentUseCase createIncidentUseCase) {
        this.objectMapper = objectMapper;
        this.detectionEngine = detectionEngine;
        this.createIncidentUseCase = createIncidentUseCase;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).TRACES_RAW}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            TraceEvent traceEvent = objectMapper.readValue(record.value(), TraceEvent.class);
            processTraceEvent(traceEvent);
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process trace record at offset {}: {}",
                    record.offset(), ex.getMessage(), ex);
            acknowledgment.acknowledge();
        }
    }

    private void processTraceEvent(TraceEvent event) {
        if (event.serviceName() == null || event.durationMs() == null) {
            return;
        }

        Map<String, Double> metrics = new HashMap<>();
        // Use span duration as p99_latency proxy for single-span evaluation
        metrics.put("p99_latency", event.durationMs().doubleValue());

        // A simple static baseline; in production this would be read from Redis/config
        metrics.put("baseline_latency", 500.0);

        long errorCount = TraceStatus.ERROR == event.status() ? 1L : 0L;
        long totalCount = 1L;

        Instant windowEnd = event.endTime() != null ? event.endTime() : Instant.now();
        Instant windowStart = event.startTime() != null
                ? event.startTime()
                : windowEnd.minusSeconds(120);

        DetectionContext context = new DetectionContext(
                event.serviceName(),
                windowStart,
                windowEnd,
                metrics,
                errorCount,
                totalCount,
                List.of(),
                null
        );

        detectionEngine.evaluate(context).ifPresent(result ->
                createIncidentUseCase.create(result)
                        .subscribe(
                                incident -> log.info("Incident {} created from traces rule {}",
                                        incident.getId(), result.ruleName()),
                                ex -> log.error("Failed to create incident from traces consumer: {}",
                                        ex.getMessage(), ex)
                        )
        );
    }
}
