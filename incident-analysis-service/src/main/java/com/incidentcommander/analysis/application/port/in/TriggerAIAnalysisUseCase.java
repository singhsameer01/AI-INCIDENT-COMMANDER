package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.common.enums.AnalysisPriority;
import com.incidentcommander.common.enums.AnalysisType;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

/**
 * Use case for triggering an AI analysis request for a given incident.
 */
public interface TriggerAIAnalysisUseCase {

    /**
     * Publishes an AI analysis request to the orchestrator topic.
     *
     * @param incidentId    the incident to analyse
     * @param analysisType  the kind of analysis requested
     * @param priority      scheduling priority for the AI orchestrator
     * @param requesterId   identifier of the person or system making the request
     * @param contextHints  optional additional context hints for the AI model
     * @return the generated request ID that can be used to poll for results
     */
    Mono<UUID> triggerAnalysis(UUID incidentId,
                               AnalysisType analysisType,
                               AnalysisPriority priority,
                               String requesterId,
                               List<String> contextHints);
}
