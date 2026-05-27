package com.incidentcommander.remediation.infrastructure.persistence.adapter;

import com.incidentcommander.common.enums.RemediationStatus;
import com.incidentcommander.common.exception.RemediationException;
import com.incidentcommander.remediation.application.port.out.RemediationRepositoryPort;
import com.incidentcommander.remediation.domain.model.RemediationAction;
import com.incidentcommander.remediation.infrastructure.persistence.entity.RemediationActionEntity;
import com.incidentcommander.remediation.infrastructure.persistence.mapper.RemediationMapper;
import com.incidentcommander.remediation.infrastructure.persistence.repository.RemediationJpaRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Component
public class RemediationRepositoryAdapter implements RemediationRepositoryPort {

    private final RemediationJpaRepository jpaRepository;
    private final RemediationMapper mapper;

    public RemediationRepositoryAdapter(
            RemediationJpaRepository jpaRepository,
            RemediationMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Mono<RemediationAction> save(RemediationAction action) {
        return Mono.fromCallable(() -> {
                    RemediationActionEntity entity = mapper.toEntity(action);
                    RemediationActionEntity saved = jpaRepository.save(entity);
                    return mapper.toDomain(saved);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<RemediationAction> findById(String id) {
        return Mono.fromCallable(() -> {
                    UUID uuid = parseUuid(id);
                    return jpaRepository.findById(uuid)
                            .map(mapper::toDomain)
                            .orElse(null);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<RemediationAction> findByIncidentId(String incidentId) {
        return Mono.fromCallable(() -> jpaRepository.findByIncidentId(incidentId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(mapper::toDomain);
    }

    @Override
    public Flux<RemediationAction> findByStatus(RemediationStatus status) {
        return Mono.fromCallable(() -> jpaRepository.findByStatus(status.name()))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(mapper::toDomain);
    }

    private UUID parseUuid(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new RemediationException("Invalid UUID format: " + id);
        }
    }
}
