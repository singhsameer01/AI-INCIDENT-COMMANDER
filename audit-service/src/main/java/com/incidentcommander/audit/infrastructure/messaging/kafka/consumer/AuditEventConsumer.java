package com.incidentcommander.audit.infrastructure.messaging.kafka.consumer;

import com.incidentcommander.audit.application.service.AuditService;
import com.incidentcommander.common.event.AuditEvent;
import com.incidentcommander.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that listens on the {@value KafkaTopics#AUDIT_EVENTS} topic
 * and delegates to {@link AuditService} for persistence.
 */
@Component
public class AuditEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuditEventConsumer.class);

    private final AuditService auditService;

    public AuditEventConsumer(AuditService auditService) {
        this.auditService = auditService;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).AUDIT_EVENTS}",
            groupId = "audit-service-group")
    public void handleAuditEvent(AuditEvent event) {
        log.debug("Received AuditEvent type={} actor={}", event.eventType(), event.actorId());
        auditService.record(event)
                .subscribe(
                        record -> log.debug("Stored audit record id={}", record.getId()),
                        error -> log.error("Failed to store audit event type={}", event.eventType(), error));
    }
}
