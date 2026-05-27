package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuditEvent(
        String eventType,
        String actorId,
        String actorRole,
        String action,
        String resourceType,
        String resourceId,
        UUID incidentId,
        String ipAddress,
        String userAgent,
        String requestId,
        Object payloadBefore,
        Object payloadAfter,
        Map<String, Object> metadata,
        Instant occurredAt
) {}
