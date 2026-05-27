package com.incidentcommander.analysis.presentation.rest;

import com.incidentcommander.analysis.application.port.in.TriggerAIAnalysisUseCase;
import com.incidentcommander.analysis.presentation.dto.AnalyzeRequest;
import com.incidentcommander.common.dto.AnalysisStatusDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;

/**
 * REST controller for triggering AI analysis on incidents.
 */
@RestController
@RequestMapping("/incidents")
public class AnalysisController {

    private final TriggerAIAnalysisUseCase triggerAIAnalysisUseCase;

    public AnalysisController(TriggerAIAnalysisUseCase triggerAIAnalysisUseCase) {
        this.triggerAIAnalysisUseCase = triggerAIAnalysisUseCase;
    }

    /**
     * POST /incidents/analyze — Triggers an AI analysis request for the given incident.
     * Requires SRE, ADMIN, or DEVELOPER role.
     *
     * @param request    the analysis request payload
     * @param authentication the authenticated principal
     * @return the analysis status DTO containing the generated request ID
     */
    @PostMapping("/analyze")
    @PreAuthorize("hasAnyRole('SRE','ADMIN','DEVELOPER')")
    public Mono<ResponseEntity<AnalysisStatusDto>> triggerAnalysis(
            @RequestBody @Validated AnalyzeRequest request,
            Authentication authentication) {

        String requesterId = authentication.getName();
        List<String> contextHints = request.contextHints() != null
                ? request.contextHints()
                : Collections.emptyList();

        return triggerAIAnalysisUseCase.triggerAnalysis(
                        request.incidentId(),
                        request.analysisType(),
                        request.priority(),
                        requesterId,
                        contextHints
                )
                .map(requestId -> new AnalysisStatusDto(
                        requestId,
                        request.incidentId(),
                        "QUEUED",
                        30 // estimated completion in seconds
                ))
                .map(ResponseEntity::ok);
    }
}
