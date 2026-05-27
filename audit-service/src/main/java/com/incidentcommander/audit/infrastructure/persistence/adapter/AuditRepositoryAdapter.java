package com.incidentcommander.audit.infrastructure.persistence.adapter;

import com.incidentcommander.audit.application.port.out.AuditRepositoryPort;
import com.incidentcommander.audit.domain.model.AuditRecord;
import com.incidentcommander.audit.infrastructure.persistence.entity.AuditRecordEntity;
import com.incidentcommander.audit.infrastructure.persistence.mapper.AuditRecordMapper;
import com.incidentcommander.audit.infrastructure.persistence.repository.AuditRecordJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.List;

/**
 * Adapts the blocking Spring Data JPA repository to the reactive
 * {@link AuditRepositoryPort} by offloading all JDBC calls onto the
 * bounded-elastic scheduler.
 */
@Component
public class AuditRepositoryAdapter implements AuditRepositoryPort {

    private final AuditRecordJpaRepository jpaRepository;
    private final AuditRecordMapper mapper;

    public AuditRepositoryAdapter(AuditRecordJpaRepository jpaRepository,
                                   AuditRecordMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Mono<AuditRecord> save(AuditRecord record) {
        return Mono.fromCallable(() -> {
                    AuditRecordEntity entity = mapper.toEntity(record);
                    AuditRecordEntity saved = jpaRepository.save(entity);
                    return mapper.toDomain(saved);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<AuditRecord> findLatest() {
        return Mono.<AuditRecord>fromCallable(() ->
                        jpaRepository.findTopByOrderByOccurredAtDesc()
                                     .map(mapper::toDomain)
                                     .orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<AuditRecord> findByFilters(String actorId, String eventType, String resourceType,
                                           Instant from, Instant to, int page, int size) {
        return Mono.fromCallable(() -> {
                    Page<AuditRecordEntity> entityPage = jpaRepository.findByFilters(
                            actorId, eventType, resourceType, from, to,
                            PageRequest.of(page, size));
                    List<AuditRecord> records = entityPage.getContent()
                            .stream()
                            .map(mapper::toDomain)
                            .toList();
                    return records;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable);
    }

    @Override
    public Mono<Long> countByFilters(String actorId, String eventType, String resourceType,
                                     Instant from, Instant to) {
        return Mono.fromCallable(() -> {
                    Page<AuditRecordEntity> entityPage = jpaRepository.findByFilters(
                            actorId, eventType, resourceType, from, to,
                            PageRequest.of(0, 1));
                    return entityPage.getTotalElements();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
