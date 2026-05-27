package com.incidentcommander.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.AnalysisPriority;
import com.incidentcommander.common.enums.AnalysisType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AnalysisRequestDto(
        @NotNull UUID incidentId,
        @NotNull AnalysisType analysisType,
        @NotNull AnalysisPriority priority,
        @Valid List<String> contextHints
) {}
