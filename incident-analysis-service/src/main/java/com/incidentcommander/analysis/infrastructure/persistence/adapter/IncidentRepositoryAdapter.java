package com.incidentcommander.analysis.infrastructure.persistence.adapter;

import com.incidentcommander.analysis.application.port.in.IncidentFilter;
import com.incidentcommander.analysis.application.port.out.IncidentRepositoryPort;
import com.incidentcommander.analysis.domain.model.Incident;
import com.incidentcommander.analysis.infrastructure.persistence.entity.IncidentEntity;
import com.incidentcommander.analysis.infrastructure.persistence.mapper.IncidentEntityMapper;
import com.incidentcommander.analysis.infrastructure.persistence.repository.IncidentJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Adapter that bridges the reactive {@link IncidentRepositoryPort} with the
 * blocking JPA {@link IncidentJpaRepository}, executing all database calls on
 * the bounded-elastic scheduler.
 */
@Component
public class IncidentRepositoryAdapter implements IncidentRepositoryPort {

    private final IncidentJpaRepository jpaRepository;
    private final IncidentEntityMapper mapper;

    public IncidentRepositoryAdapter(IncidentJpaRepository jpaRepository,
                                     IncidentEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Mono<Incident> save(Incident incident) {
        return Mono.fromCallable(() -> {
            var entity = mapper.toEntity(incident);
            var saved = jpaRepository.save(entity);
            return mapper.toDomain(saved);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Incident> findById(UUID id) {
        return Mono.fromCallable(() ->
                jpaRepository.findById(id)
                        .map(mapper::toDomain)
                        .orElseThrow(() -> new NoSuchElementException("Incident not found: " + id))
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Mono<Page<Incident>> findAll(IncidentFilter filter, Pageable pageable) {
        return Mono.fromCallable(() -> {
            String severity = filter.severity() != null ? filter.severity().name() : null;
            String status = filter.status() != null ? filter.status().name() : null;

            Page<IncidentEntity> entityPage = jpaRepository.findAllWithFilters(
                    severity,
                    status,
                    filter.service(),
                    filter.from(),
                    filter.to(),
                    pageable
            );
            List<Incident> domainList = entityPage.getContent().stream()
                    .map(mapper::toDomain)
                    .toList();
            Page<Incident> result = new PageImpl<>(domainList, pageable, entityPage.getTotalElements());
            return result;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<Boolean> existsById(UUID id) {
        return Mono.fromCallable(() -> jpaRepository.existsById(id))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
