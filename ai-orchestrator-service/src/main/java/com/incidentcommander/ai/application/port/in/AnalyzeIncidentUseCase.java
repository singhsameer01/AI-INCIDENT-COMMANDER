package com.incidentcommander.ai.application.port.in;

import com.incidentcommander.ai.domain.model.IncidentAnalysis;
import com.incidentcommander.common.enums.AnalysisPriority;
import com.incidentcommander.common.enums.AnalysisType;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Inbound port: trigger an AI-powered incident analysis.
 */
public interface AnalyzeIncidentUseCase {

    Mono<IncidentAnalysis> analyze(
            String incidentId,
            AnalysisType analysisType,
            AnalysisPriority priority,
            List<String> contextHints);
}
