package com.incidentcommander.ai.infrastructure.messaging.kafka.producer;

import com.incidentcommander.ai.application.port.out.AnalysisEventPublisherPort;
import com.incidentcommander.common.event.AIAnalysisResponseEvent;
import com.incidentcommander.common.event.AuditEvent;
import com.incidentcommander.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Kafka producer that publishes AI analysis response events and audit events.
 * Implements {@link AnalysisEventPublisherPort}.
 */
@Component
public class AIAnalysisResponsePublisher implements AnalysisEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(AIAnalysisResponsePublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public AIAnalysisResponsePublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public Mono<Void> publishResponse(AIAnalysisResponseEvent event) {
        return Mono.fromRunnable(() -> {
            String key = event.incidentId() != null ? event.incidentId().toString() : event.requestId().toString();
            kafkaTemplate.send(KafkaTopics.AI_ANALYSIS_RESPONSE, key, event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish AI analysis response for incidentId={}: {}",
                                    event.incidentId(), ex.getMessage(), ex);
                        } else {
                            log.debug("Published AI analysis response for incidentId={}", event.incidentId());
                        }
                    });
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    @Override
    public Mono<Void> publishAudit(AuditEvent event) {
        return Mono.fromRunnable(() -> {
            String key = event.resourceId() != null ? event.resourceId() : event.eventType();
            kafkaTemplate.send(KafkaTopics.AUDIT_EVENTS, key, event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Failed to publish audit event type={}: {}",
                                    event.eventType(), ex.getMessage(), ex);
                        } else {
                            log.debug("Published audit event type={}", event.eventType());
                        }
                    });
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}
