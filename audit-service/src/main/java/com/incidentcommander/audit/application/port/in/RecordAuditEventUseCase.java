package com.incidentcommander.audit.application.port.in;

import com.incidentcommander.audit.domain.model.AuditRecord;
import com.incidentcommander.common.event.AuditEvent;
import reactor.core.publisher.Mono;

/**
 * Inbound port: record a single audit event into the tamper-evident chain.
 */
public interface RecordAuditEventUseCase {

    /**
     * Records the given {@link AuditEvent}, computes its chain hash, persists it,
     * and returns the resulting {@link AuditRecord}.
     *
     * @param event the audit event to persist
     * @return a {@link Mono} emitting the saved {@link AuditRecord}
     */
    Mono<AuditRecord> record(AuditEvent event);
}
