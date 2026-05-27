package com.incidentcommander.analysis.infrastructure.messaging.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.analysis.application.port.in.CreateIncidentUseCase;
import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.RuleBasedDetectionEngine;
import com.incidentcommander.common.event.LogEvent;
import com.incidentcommander.common.enums.LogSeverity;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kafka consumer for the {@code logs.raw} topic.
 *
 * <p>Aggregates log events by service, computes error rates, builds a
 * {@link DetectionContext}, and delegates to the {@link RuleBasedDetectionEngine}.
 * Any detected incident is forwarded to the {@link CreateIncidentUseCase}.</p>
 */
@Component
public class LogsKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(LogsKafkaConsumer.class);

    private final ObjectMapper objectMapper;
    private final RuleBasedDetectionEngine detectionEngine;
    private final CreateIncidentUseCase createIncidentUseCase;

    public LogsKafkaConsumer(ObjectMapper objectMapper,
                              RuleBasedDetectionEngine detectionEngine,
                              CreateIncidentUseCase createIncidentUseCase) {
        this.objectMapper = objectMapper;
        this.detectionEngine = detectionEngine;
        this.createIncidentUseCase = createIncidentUseCase;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).LOGS_RAW}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            LogEvent logEvent = objectMapper.readValue(record.value(), LogEvent.class);
            processLogEvent(logEvent);
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process log record at offset {}: {}",
                    record.offset(), ex.getMessage(), ex);
            acknowledgment.acknowledge(); // Acknowledge to avoid infinite retry; DLQ handles it
        }
    }

    private void processLogEvent(LogEvent logEvent) {
        if (logEvent.serviceName() == null) {
            return;
        }

        long errorCount = isError(logEvent) ? 1L : 0L;
        long totalCount = 1L;
        List<String> recentErrors = new ArrayList<>();

        if (isError(logEvent) && logEvent.message() != null) {
            recentErrors.add(logEvent.message());
        }

        Map<String, Double> metrics = new HashMap<>();
        // Populate p99 latency if available from metadata
        if (logEvent.metadata() != null) {
            String latency = logEvent.metadata().get("p99_latency");
            if (latency != null) {
                try {
                    metrics.put("p99_latency", Double.parseDouble(latency));
                } catch (NumberFormatException ignored) { }
            }
        }

        Instant now = Instant.now();
        Instant windowStart = logEvent.timestamp() != null
                ? logEvent.timestamp().minusSeconds(120)
                : now.minusSeconds(120);

        DetectionContext context = new DetectionContext(
                logEvent.serviceName(),
                windowStart,
                now,
                metrics,
                errorCount,
                totalCount,
                recentErrors,
                null // deployment correlation handled by DeploymentsKafkaConsumer
        );

        detectionEngine.evaluate(context).ifPresent(result ->
                createIncidentUseCase.create(result)
                        .subscribe(
                                incident -> log.info("Incident {} created from logs rule {}",
                                        incident.getId(), result.ruleName()),
                                ex -> log.error("Failed to create incident from logs consumer: {}",
                                        ex.getMessage(), ex)
                        )
        );
    }

    private boolean isError(LogEvent logEvent) {
        return logEvent.severity() == LogSeverity.ERROR
                || logEvent.severity() == LogSeverity.FATAL;
    }
}
