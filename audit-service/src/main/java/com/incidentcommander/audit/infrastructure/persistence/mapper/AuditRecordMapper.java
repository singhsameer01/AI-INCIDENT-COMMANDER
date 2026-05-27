package com.incidentcommander.audit.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.audit.domain.model.AuditRecord;
import com.incidentcommander.audit.infrastructure.persistence.entity.AuditRecordEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.Map;

/**
 * MapStruct mapper that converts between the domain model {@link AuditRecord}
 * and the JPA entity {@link AuditRecordEntity}.
 *
 * <p>The {@code metadata} field is stored as a JSON string in the entity and
 * as a {@code Map<String, String>} in the domain — custom conversion methods
 * handle serialisation and deserialisation via Jackson.
 */
@Mapper(componentModel = "spring")
public abstract class AuditRecordMapper {

    private static final Logger log = LoggerFactory.getLogger(AuditRecordMapper.class);

    @Autowired
    protected ObjectMapper objectMapper;

    // -----------------------------------------------------------------------
    // Entity → Domain
    // -----------------------------------------------------------------------

    @Mapping(target = "id", expression = "java(entity.getId() != null ? entity.getId().toString() : null)")
    @Mapping(target = "metadata", source = "metadata", qualifiedByName = "jsonToMap")
    public abstract AuditRecord toDomain(AuditRecordEntity entity);

    // -----------------------------------------------------------------------
    // Domain → Entity
    // -----------------------------------------------------------------------

    @Mapping(target = "id", expression = "java(domain.getId() != null ? java.util.UUID.fromString(domain.getId()) : null)")
    @Mapping(target = "metadata", source = "metadata", qualifiedByName = "mapToJson")
    public abstract AuditRecordEntity toEntity(AuditRecord domain);

    // -----------------------------------------------------------------------
    // Custom converters
    // -----------------------------------------------------------------------

    @Named("jsonToMap")
    protected Map<String, String> jsonToMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (JsonProcessingException e) {
            log.warn("Could not deserialize metadata JSON '{}', returning empty map", json, e);
            return Collections.emptyMap();
        }
    }

    @Named("mapToJson")
    protected String mapToJson(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            log.warn("Could not serialize metadata map, storing null", e);
            return null;
        }
    }
}
