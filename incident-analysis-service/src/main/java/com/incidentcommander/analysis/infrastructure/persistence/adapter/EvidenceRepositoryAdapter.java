package com.incidentcommander.analysis.infrastructure.persistence.adapter;

import com.incidentcommander.analysis.application.port.out.EvidenceRepositoryPort;
import com.incidentcommander.analysis.domain.model.IncidentEvidence;
import com.incidentcommander.analysis.infrastructure.persistence.entity.EvidenceEntity;
import com.incidentcommander.analysis.infrastructure.persistence.entity.IncidentEntity;
import com.incidentcommander.analysis.infrastructure.persistence.repository.EvidenceJpaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter bridging the reactive {@link EvidenceRepositoryPort} with the
 * blocking JPA {@link EvidenceJpaRepository}.
 */
@Component
public class EvidenceRepositoryAdapter implements EvidenceRepositoryPort {

    private final EvidenceJpaRepository jpaRepository;
    private final ObjectMapper objectMapper;

    public EvidenceRepositoryAdapter(EvidenceJpaRepository jpaRepository,
                                     ObjectMapper objectMapper) {
        this.jpaRepository = jpaRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<IncidentEvidence> save(IncidentEvidence evidence) {
        return Mono.fromCallable(() -> {
            EvidenceEntity entity = toEntity(evidence);
            EvidenceEntity saved = jpaRepository.save(entity);
            return toDomain(saved);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<IncidentEvidence> findByIncidentId(UUID incidentId) {
        return Mono.fromCallable(() -> jpaRepository.findByIncidentId(incidentId))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(entities -> Flux.fromIterable(
                        entities.stream().map(this::toDomain).toList()
                ));
    }

    // -------------------------------------------------------------------------
    // Private mapping helpers
    // -------------------------------------------------------------------------

    private EvidenceEntity toEntity(IncidentEvidence domain) {
        EvidenceEntity entity = new EvidenceEntity();
        entity.setId(domain.getId());

        // Lightweight reference — only the ID is needed for the FK
        IncidentEntity incidentRef = new IncidentEntity();
        incidentRef.setId(domain.getIncidentId());
        entity.setIncident(incidentRef);

        entity.setEvidenceType(domain.getEvidenceType());
        entity.setSourceSystem(domain.getSourceSystem());
        entity.setCollectedAt(domain.getCollectedAt());
        entity.setTimeWindowStart(domain.getTimeWindowStart());
        entity.setTimeWindowEnd(domain.getTimeWindowEnd());
        entity.setData(dataToJson(domain.getData()));
        entity.setSummary(domain.getSummary());
        entity.setRelevanceScore(domain.getRelevanceScore());
        entity.setCreatedAt(domain.getCreatedAt());
        return entity;
    }

    private IncidentEvidence toDomain(EvidenceEntity entity) {
        IncidentEvidence evidence = IncidentEvidence.create(
                entity.getIncident().getId(),
                entity.getEvidenceType(),
                entity.getSourceSystem(),
                entity.getTimeWindowStart(),
                entity.getTimeWindowEnd(),
                jsonToData(entity.getData())
        );
        evidence.setId(entity.getId());
        evidence.setCollectedAt(entity.getCollectedAt());
        evidence.setSummary(entity.getSummary());
        evidence.setRelevanceScore(entity.getRelevanceScore());
        evidence.setCreatedAt(entity.getCreatedAt());
        return evidence;
    }

    private String dataToJson(Map<String, Object> data) {
        if (data == null) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private Map<String, Object> jsonToData(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            return Collections.emptyMap();
        }
    }
}
