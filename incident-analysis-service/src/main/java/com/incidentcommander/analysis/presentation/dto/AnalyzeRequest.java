package com.incidentcommander.analysis.presentation.dto;

import com.incidentcommander.common.enums.AnalysisPriority;
import com.incidentcommander.common.enums.AnalysisType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * Request body for triggering an AI analysis on an incident.
 */
public record AnalyzeRequest(
        @NotNull(message = "Incident ID must not be null")
        UUID incidentId,

        @NotNull(message = "Analysis type must not be null")
        AnalysisType analysisType,

        @NotNull(message = "Priority must not be null")
        AnalysisPriority priority,

        @Size(max = 5, message = "At most 5 context hints are allowed")
        List<String> contextHints
) {}
