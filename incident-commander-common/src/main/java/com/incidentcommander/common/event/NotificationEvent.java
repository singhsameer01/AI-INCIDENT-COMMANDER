package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.NotificationChannel;
import com.incidentcommander.common.enums.NotificationType;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificationEvent(
        NotificationType notificationType,
        UUID incidentId,
        IncidentSeverity severity,
        String title,
        String message,
        List<String> recipients,
        NotificationChannel preferredChannel,
        Map<String, Object> metadata,
        Instant createdAt
) {}
