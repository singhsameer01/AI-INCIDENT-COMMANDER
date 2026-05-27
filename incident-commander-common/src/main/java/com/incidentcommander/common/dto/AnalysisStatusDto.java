package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AnalysisStatusDto(
        UUID requestId,
        UUID incidentId,
        String status,
        Integer estimatedCompletionSeconds
) {}
