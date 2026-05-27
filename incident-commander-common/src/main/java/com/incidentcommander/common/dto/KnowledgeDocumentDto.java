package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.DocumentType;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record KnowledgeDocumentDto(
        UUID id,
        String title,
        DocumentType documentType,
        String source,
        Double similarity
) {}
