package com.incidentcommander.ai.infrastructure.persistence.adapter;

import com.incidentcommander.ai.application.port.out.AnalysisRepositoryPort;
import com.incidentcommander.ai.domain.model.IncidentAnalysis;
import com.incidentcommander.ai.infrastructure.persistence.mapper.AnalysisMapper;
import com.incidentcommander.ai.infrastructure.persistence.repository.AIAnalysisJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

/**
 * Hexagonal adapter: bridges the reactive {@link AnalysisRepositoryPort} to the
 * blocking JPA repository, executing all DB operations on a bounded-elastic thread pool.
 */
@Component
public class AnalysisRepositoryAdapter implements AnalysisRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(AnalysisRepositoryAdapter.class);

    private final AIAnalysisJpaRepository jpaRepository;
    private final AnalysisMapper mapper;

    public AnalysisRepositoryAdapter(AIAnalysisJpaRepository jpaRepository, AnalysisMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Mono<IncidentAnalysis> save(IncidentAnalysis analysis) {
        return Mono.fromCallable(() -> {
            var entity = mapper.toEntity(analysis);
            var saved = jpaRepository.save(entity);
            return mapper.toDomain(saved);
        }).subscribeOn(Schedulers.boundedElastic())
                .doOnError(e -> log.error("Failed to save analysis id={}: {}", analysis.getId(), e.getMessage()));
    }

    @Override
    public Mono<IncidentAnalysis> findById(String id) {
        return Mono.fromCallable(() -> {
            UUID uuid;
            try {
                uuid = UUID.fromString(id);
            } catch (IllegalArgumentException e) {
                uuid = UUID.nameUUIDFromBytes(id.getBytes());
            }
            return jpaRepository.findById(uuid)
                    .map(mapper::toDomain)
                    .orElse(null);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<IncidentAnalysis> findByIncidentId(String incidentId) {
        return Mono.fromCallable(() -> jpaRepository.findByIncidentId(incidentId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(mapper::toDomain);
    }
}
