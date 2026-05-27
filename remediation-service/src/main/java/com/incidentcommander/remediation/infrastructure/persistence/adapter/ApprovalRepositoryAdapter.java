package com.incidentcommander.remediation.infrastructure.persistence.adapter;

import com.incidentcommander.common.exception.RemediationException;
import com.incidentcommander.remediation.application.port.out.ApprovalRepositoryPort;
import com.incidentcommander.remediation.domain.model.ApprovalRequest;
import com.incidentcommander.remediation.infrastructure.persistence.entity.ApprovalRequestEntity;
import com.incidentcommander.remediation.infrastructure.persistence.mapper.RemediationMapper;
import com.incidentcommander.remediation.infrastructure.persistence.repository.ApprovalJpaRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

@Component
public class ApprovalRepositoryAdapter implements ApprovalRepositoryPort {

    private final ApprovalJpaRepository jpaRepository;
    private final RemediationMapper mapper;

    public ApprovalRepositoryAdapter(
            ApprovalJpaRepository jpaRepository,
            RemediationMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Mono<ApprovalRequest> save(ApprovalRequest request) {
        return Mono.fromCallable(() -> {
                    ApprovalRequestEntity entity = mapper.toEntity(request);
                    ApprovalRequestEntity saved = jpaRepository.save(entity);
                    return mapper.toDomain(saved);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<ApprovalRequest> findById(String id) {
        return Mono.fromCallable(() -> {
                    UUID uuid = parseUuid(id);
                    return jpaRepository.findById(uuid)
                            .map(mapper::toDomain)
                            .orElse(null);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<ApprovalRequest> findByRemediationActionId(String remediationActionId) {
        return Mono.fromCallable(() ->
                        jpaRepository.findByRemediationActionId(remediationActionId)
                                .map(mapper::toDomain)
                                .orElse(null))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private UUID parseUuid(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new RemediationException("Invalid UUID format: " + id);
        }
    }
}
