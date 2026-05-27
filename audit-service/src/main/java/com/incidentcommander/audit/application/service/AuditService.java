package com.incidentcommander.audit.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.audit.application.port.in.QueryAuditRecordsUseCase;
import com.incidentcommander.audit.application.port.in.RecordAuditEventUseCase;
import com.incidentcommander.audit.application.port.out.AuditRepositoryPort;
import com.incidentcommander.audit.domain.model.AuditRecord;
import com.incidentcommander.audit.domain.service.HashChainService;
import com.incidentcommander.common.event.AuditEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Application service implementing both inbound use-case ports.
 * Uses constructor injection only; bridges the reactive world with the
 * blocking JPA repository via {@code Mono.fromCallable}.
 */
@Service
public class AuditService implements RecordAuditEventUseCase, QueryAuditRecordsUseCase {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditRepositoryPort repository;
    private final HashChainService hashChainService;
    private final ObjectMapper objectMapper;

    public AuditService(AuditRepositoryPort repository,
                        HashChainService hashChainService,
                        ObjectMapper objectMapper) {
        this.repository = repository;
        this.hashChainService = hashChainService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<AuditRecord> record(AuditEvent event) {
        return repository.findLatest()
                .map(AuditRecord::getRecordHash)
                .switchIfEmpty(Mono.just(""))
                .flatMap(prevHash -> {
                    String effectivePrevHash = prevHash.isEmpty() ? null : prevHash;

                    String newHash = hashChainService.computeHash(
                            effectivePrevHash,
                            event.eventType(),
                            event.actorId(),
                            event.action(),
                            event.occurredAt(),
                            event.resourceId());

                    AuditRecord auditRecord = new AuditRecord(
                            UUID.randomUUID().toString(),
                            event.eventType(),
                            event.actorId(),
                            event.actorRole(),
                            event.action(),
                            event.resourceType(),
                            event.resourceId(),
                            event.incidentId() != null ? event.incidentId().toString() : null,
                            event.ipAddress(),
                            event.userAgent(),
                            event.requestId(),
                            toJsonString(event.payloadBefore()),
                            toJsonString(event.payloadAfter()),
                            toStringValueMap(event.metadata()),
                            event.occurredAt(),
                            newHash,
                            effectivePrevHash);

                    return repository.save(auditRecord);
                })
                .doOnSuccess(r -> log.debug("Persisted audit record id={} hash={}", r.getId(), r.getRecordHash()))
                .doOnError(e -> log.error("Failed to persist audit event type={}", event.eventType(), e));
    }

    @Override
    public Flux<AuditRecord> query(String actorId, String eventType, String resourceType,
                                   Instant from, Instant to, int page, int size) {
        return repository.findByFilters(actorId, eventType, resourceType, from, to, page, size);
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private String toJsonString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String s) {
            return s;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.warn("Could not serialize payload to JSON, using toString()", e);
            return value.toString();
        }
    }

    private Map<String, String> toStringValueMap(Map<String, Object> source) {
        if (source == null) {
            return null;
        }
        Map<String, String> result = new HashMap<>();
        source.forEach((k, v) -> result.put(k, v != null ? v.toString() : null));
        return result;
    }
}
