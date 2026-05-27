package com.incidentcommander.remediation.infrastructure.messaging.kafka.consumer;

import com.incidentcommander.common.event.RemediationRequestEvent;
import com.incidentcommander.common.kafka.KafkaTopics;
import com.incidentcommander.remediation.application.service.RemediationManagementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RemediationRequestConsumer {

    private static final Logger log = LoggerFactory.getLogger(RemediationRequestConsumer.class);

    private final RemediationManagementService service;

    public RemediationRequestConsumer(RemediationManagementService service) {
        this.service = service;
    }

    @KafkaListener(
            topics = KafkaTopics.REMEDIATION_REQUEST,
            groupId = "remediation-group",
            containerFactory = "remediationRequestListenerContainerFactory")
    public void handleRequest(RemediationRequestEvent event) {
        log.info("Received remediation request event for incident: {}, action: {}",
                event.incidentId(), event.actionType());

        service.execute(
                        event.incidentId() != null ? event.incidentId().toString() : null,
                        event.actionType(),
                        event.targetResource(),
                        event.namespace(),
                        event.parameters(),
                        event.requestedBy(),
                        event.reason())
                .doOnSuccess(action -> log.info("Remediation action created: {}", action.getId()))
                .doOnError(ex -> log.error("Failed to process remediation request: {}", ex.getMessage()))
                .subscribe();
    }
}
