package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.AnalysisPriority;
import com.incidentcommander.common.enums.AnalysisType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AIAnalysisRequestEvent(
        UUID requestId,
        UUID incidentId,
        AnalysisType analysisType,
        AnalysisPriority priority,
        TelemetryWindow telemetryWindow,
        String requesterId,
        List<String> contextHints
) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record TelemetryWindow(
            Instant start,
            Instant end
    ) {}
}
