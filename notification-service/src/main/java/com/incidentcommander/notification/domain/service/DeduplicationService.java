package com.incidentcommander.notification.domain.service;

import com.incidentcommander.common.enums.NotificationChannel;
import com.incidentcommander.common.enums.NotificationType;

/**
 * Pure-Java domain service for generating notification deduplication keys.
 *
 * <p>No Spring annotations — instantiated explicitly by application-layer
 * configuration. Constructor injection only.</p>
 */
public class DeduplicationService {

    public DeduplicationService() {
        // no dependencies
    }

    /**
     * Generates a stable deduplication key that uniquely identifies a
     * (type, incident, channel) tuple.
     *
     * @param type      the kind of notification
     * @param incidentId the incident identifier
     * @param channel   the target delivery channel
     * @return colon-delimited composite key
     */
    public String generateKey(NotificationType type, String incidentId, NotificationChannel channel) {
        return type.name() + ":" + incidentId + ":" + channel.name();
    }
}
