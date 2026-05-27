package com.incidentcommander.notification.domain.model;

import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.NotificationChannel;
import com.incidentcommander.common.enums.NotificationType;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Internal domain model representing a resolved, ready-to-dispatch notification.
 * Created from a {@link com.incidentcommander.common.event.NotificationEvent} after
 * deduplication has confirmed it should proceed.
 */
public record NotificationRequest(
        String id,
        NotificationType type,
        String incidentId,
        IncidentSeverity severity,
        String title,
        String message,
        List<String> recipients,
        NotificationChannel channel,
        Map<String, Object> metadata,
        Instant createdAt
) {}
