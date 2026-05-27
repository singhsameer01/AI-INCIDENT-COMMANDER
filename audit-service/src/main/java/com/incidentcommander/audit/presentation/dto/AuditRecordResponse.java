package com.incidentcommander.audit.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * Response DTO for a single audit record. Sensitive payload fields are
 * intentionally omitted to avoid leaking confidential data through the API.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuditRecordResponse(
        String id,
        String eventType,
        String actorId,
        String actorRole,
        String action,
        String resourceType,
        String resourceId,
        String incidentId,
        Instant occurredAt,
        String recordHash,
        String prevRecordHash
) {}
