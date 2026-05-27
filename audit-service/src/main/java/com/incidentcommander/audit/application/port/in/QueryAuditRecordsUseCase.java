package com.incidentcommander.audit.application.port.in;

import com.incidentcommander.audit.domain.model.AuditRecord;
import reactor.core.publisher.Flux;

import java.time.Instant;

/**
 * Inbound port: query audit records with optional filter criteria.
 */
public interface QueryAuditRecordsUseCase {

    /**
     * Returns a stream of {@link AuditRecord} objects matching the supplied filters.
     * All filter parameters are optional (pass {@code null} to omit).
     *
     * @param actorId      filter by actor identifier
     * @param eventType    filter by event type
     * @param resourceType filter by resource type
     * @param from         lower bound for {@code occurredAt} (inclusive)
     * @param to           upper bound for {@code occurredAt} (inclusive)
     * @param page         zero-based page number
     * @param size         page size
     * @return a {@link Flux} of matching {@link AuditRecord} items
     */
    Flux<AuditRecord> query(
            String actorId,
            String eventType,
            String resourceType,
            Instant from,
            Instant to,
            int page,
            int size);
}
