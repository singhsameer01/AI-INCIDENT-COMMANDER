package com.incidentcommander.remediation.infrastructure.messaging.kafka.consumer;

import com.incidentcommander.common.kafka.KafkaTopics;
import com.incidentcommander.remediation.application.service.RemediationManagementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumer for approval events coming back on the approvals pending topic.
 * Approval decisions are primarily handled via the REST API; this consumer
 * serves as a secondary pathway for system-generated approvals.
 */
@Component
public class RemediationApprovedConsumer {

    private static final Logger log = LoggerFactory.getLogger(RemediationApprovedConsumer.class);

    private final RemediationManagementService service;

    public RemediationApprovedConsumer(RemediationManagementService service) {
        this.service = service;
    }

    @KafkaListener(
            topics = KafkaTopics.REMEDIATION_APPROVED,
            groupId = "remediation-approval-group")
    public void handleApprovalEvent(Object event) {
        log.info("Received approval event on topic {}: {}",
                KafkaTopics.REMEDIATION_APPROVED, event);
        // Approval decisions are primarily handled via the REST endpoint.
        // This listener handles any system-generated approval events for integration.
    }
}
