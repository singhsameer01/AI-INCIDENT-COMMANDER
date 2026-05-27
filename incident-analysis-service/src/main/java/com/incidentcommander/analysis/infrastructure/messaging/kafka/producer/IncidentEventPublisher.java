package com.incidentcommander.analysis.infrastructure.messaging.kafka.producer;

import com.incidentcommander.analysis.application.port.out.IncidentEventPublisherPort;
import com.incidentcommander.common.event.AIAnalysisRequestEvent;
import com.incidentcommander.common.event.IncidentDetectedEvent;
import com.incidentcommander.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Kafka-backed implementation of {@link IncidentEventPublisherPort}.
 * Sends events to the appropriate topics using {@link KafkaTopics} constants.
 */
@Component
public class IncidentEventPublisher implements IncidentEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public IncidentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public Mono<Void> publishDetected(IncidentDetectedEvent event) {
        return Mono.fromRunnable(() -> {
            String key = event.incidentId().toString();
            kafkaTemplate.send(KafkaTopics.INCIDENTS_DETECTED, key, event);
            log.debug("Published IncidentDetectedEvent for incident {} to topic {}",
                    event.incidentId(), KafkaTopics.INCIDENTS_DETECTED);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .then()
        .doOnError(ex -> log.error("Failed to publish IncidentDetectedEvent for incident {}: {}",
                event.incidentId(), ex.getMessage(), ex));
    }

    @Override
    public Mono<Void> publishAIAnalysisRequest(AIAnalysisRequestEvent event) {
        return Mono.fromRunnable(() -> {
            String key = event.incidentId().toString();
            kafkaTemplate.send(KafkaTopics.AI_ANALYSIS_REQUEST, key, event);
            log.debug("Published AIAnalysisRequestEvent {} for incident {} to topic {}",
                    event.requestId(), event.incidentId(), KafkaTopics.AI_ANALYSIS_REQUEST);
        })
        .subscribeOn(Schedulers.boundedElastic())
        .then()
        .doOnError(ex -> log.error("Failed to publish AIAnalysisRequestEvent {} for incident {}: {}",
                event.requestId(), event.incidentId(), ex.getMessage(), ex));
    }
}
