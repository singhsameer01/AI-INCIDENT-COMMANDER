package com.incidentcommander.analysis.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.analysis.domain.model.Incident;
import com.incidentcommander.analysis.infrastructure.persistence.entity.IncidentEntity;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Mapper between the {@link IncidentEntity} JPA entity and the {@link Incident} domain model.
 *
 * <p>Handles the following type conversions:
 * <ul>
 *   <li>{@code String[] affectedServices} ↔ {@code List<String>}</li>
 *   <li>{@code String severity} ↔ {@link IncidentSeverity} enum</li>
 *   <li>{@code String status}   ↔ {@link IncidentStatus}   enum</li>
 *   <li>{@code String tags} (JSONB) ↔ {@code Map<String, String>}</li>
 * </ul>
 */
@Component
public class IncidentEntityMapper {

    private final ObjectMapper objectMapper;

    public IncidentEntityMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // -------------------------------------------------------------------------
    // Entity → Domain
    // -------------------------------------------------------------------------

    /**
     * Reconstructs an {@link Incident} domain object from a persisted entity.
     * Uses package-private setters on the domain model to bypass the constructor.
     */
    public Incident toDomain(IncidentEntity entity) {
        if (entity == null) {
            return null;
        }
        Incident incident = Incident.create(
                entity.getTitle(),
                IncidentSeverity.valueOf(entity.getSeverity()),
                entity.getPrimaryService(),
                arrayToList(entity.getAffectedServices()),
                entity.getDetectionRule()
        );
        // Overwrite the auto-generated fields with persisted values
        incident.setId(entity.getId());
        incident.setDescription(entity.getDescription());
        incident.setStatus(IncidentStatus.valueOf(entity.getStatus()));
        incident.setDetectedAt(entity.getDetectedAt());
        incident.setAcknowledgedAt(entity.getAcknowledgedAt());
        incident.setResolvedAt(entity.getResolvedAt());
        incident.setClosedAt(entity.getClosedAt());
        if (entity.getDeploymentCorrelationId() != null) {
            incident.setDeploymentCorrelationId(entity.getDeploymentCorrelationId().toString());
        }
        incident.setAssignedTo(entity.getAssignedTo());
        incident.setTags(jsonToMap(entity.getTags()));
        incident.setCreatedAt(entity.getCreatedAt());
        incident.setUpdatedAt(entity.getUpdatedAt());
        return incident;
    }

    // -------------------------------------------------------------------------
    // Domain → Entity
    // -------------------------------------------------------------------------

    /**
     * Converts a domain {@link Incident} to a JPA {@link IncidentEntity}.
     */
    public IncidentEntity toEntity(Incident domain) {
        if (domain == null) {
            return null;
        }
        IncidentEntity entity = new IncidentEntity();
        entity.setId(domain.getId());
        entity.setTitle(domain.getTitle());
        entity.setDescription(domain.getDescription());
        entity.setSeverity(domain.getSeverity().name());
        entity.setStatus(domain.getStatus().name());
        entity.setDetectedAt(domain.getDetectedAt());
        entity.setAcknowledgedAt(domain.getAcknowledgedAt());
        entity.setResolvedAt(domain.getResolvedAt());
        entity.setClosedAt(domain.getClosedAt());
        entity.setPrimaryService(domain.getPrimaryService());
        entity.setAffectedServices(listToArray(domain.getAffectedServices()));
        entity.setDetectionRule(domain.getDetectionRule());
        if (domain.getDeploymentCorrelationId() != null) {
            try {
                entity.setDeploymentCorrelationId(
                        java.util.UUID.fromString(domain.getDeploymentCorrelationId()));
            } catch (IllegalArgumentException ignored) {
                // Not a valid UUID — leave as null
            }
        }
        entity.setAssignedTo(domain.getAssignedTo());
        entity.setTags(mapToJson(domain.getTags()));
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    // -------------------------------------------------------------------------
    // Conversion helpers
    // -------------------------------------------------------------------------

    private List<String> arrayToList(String[] array) {
        if (array == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(array);
    }

    private String[] listToArray(List<String> list) {
        if (list == null) {
            return new String[0];
        }
        return list.toArray(String[]::new);
    }

    private Map<String, String> jsonToMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (JsonProcessingException e) {
            return Collections.emptyMap();
        }
    }

    private String mapToJson(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
