package com.incidentcommander.ai.infrastructure.persistence.mapper;

import com.incidentcommander.ai.domain.model.IncidentAnalysis;
import com.incidentcommander.ai.domain.model.RootCauseAnalysis;
import com.incidentcommander.ai.infrastructure.persistence.entity.AIAnalysisEntity;
import com.incidentcommander.common.enums.AnalysisType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * MapStruct mapper between the {@link IncidentAnalysis} domain model and
 * the {@link AIAnalysisEntity} JPA entity.
 *
 * <p>UUID <-> String conversion and JSON list serialisation for
 * {@code ragDocumentsUsed} are handled via named mappings.</p>
 */
@Mapper(componentModel = "spring")
public interface AnalysisMapper {

    /**
     * Maps domain model to JPA entity for persistence.
     * Fields not present in the entity (rootCauseAnalysis object, recommendations object) are
     * flattened into scalar columns or explicitly ignored.
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "stringToUuid")
    @Mapping(target = "analysisType", source = "analysisType", qualifiedByName = "analysisTypeToString")
    @Mapping(target = "rootCauseSummary", source = "rootCauseAnalysis", qualifiedByName = "rcaToSummary")
    @Mapping(target = "confidenceScore", source = "rootCauseAnalysis", qualifiedByName = "rcaToConfidence")
    @Mapping(target = "ragDocumentsUsed", source = "ragDocumentsUsed", qualifiedByName = "listToJson")
    AIAnalysisEntity toEntity(IncidentAnalysis analysis);

    // MapStruct will auto-map: incidentId, status, inputTokens, outputTokens, latencyMs,
    // modelProvider, modelName, errorMessage, createdAt, completedAt by name.

    /**
     * Maps JPA entity back to domain model after loading from DB.
     */
    @Mapping(target = "id", source = "id", qualifiedByName = "uuidToString")
    @Mapping(target = "analysisType", source = "analysisType", qualifiedByName = "stringToAnalysisType")
    @Mapping(target = "rootCauseAnalysis", ignore = true)   // RCA is reconstructed separately when needed
    @Mapping(target = "recommendations", ignore = true)      // Recommendations are reconstructed separately
    @Mapping(target = "ragDocumentsUsed", source = "ragDocumentsUsed", qualifiedByName = "jsonToList")
    IncidentAnalysis toDomain(AIAnalysisEntity entity);

    // -------------------------------------------------------------------------
    // Conversion helpers
    // -------------------------------------------------------------------------

    @Named("stringToUuid")
    default UUID stringToUuid(String id) {
        if (id == null) return null;
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return UUID.nameUUIDFromBytes(id.getBytes());
        }
    }

    @Named("uuidToString")
    default String uuidToString(UUID id) {
        return id != null ? id.toString() : null;
    }

    @Named("analysisTypeToString")
    default String analysisTypeToString(AnalysisType type) {
        return type != null ? type.name() : null;
    }

    @Named("stringToAnalysisType")
    default AnalysisType stringToAnalysisType(String type) {
        if (type == null) return null;
        try {
            return AnalysisType.valueOf(type);
        } catch (IllegalArgumentException e) {
            return AnalysisType.ROOT_CAUSE;
        }
    }

    @Named("rcaToSummary")
    default String rcaToSummary(RootCauseAnalysis rca) {
        return rca != null ? rca.rootCauseSummary() : null;
    }

    @Named("rcaToConfidence")
    default Double rcaToConfidence(RootCauseAnalysis rca) {
        return rca != null ? rca.confidenceScore() : null;
    }

    @Named("listToJson")
    default String listToJson(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        return "[\"" + String.join("\",\"", list) + "\"]";
    }

    @Named("jsonToList")
    default List<String> jsonToList(String json) {
        if (json == null || json.isBlank() || json.equals("[]")) return List.of();
        // Simple JSON array string parsing: ["a","b","c"] -> [a, b, c]
        String trimmed = json.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        return Arrays.stream(trimmed.split(","))
                .map(s -> s.trim().replaceAll("^\"|\"$", ""))
                .filter(s -> !s.isBlank())
                .toList();
    }
}
