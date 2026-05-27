package com.incidentcommander.analysis.application.service;

import com.incidentcommander.analysis.application.port.in.*;
import com.incidentcommander.analysis.application.port.out.EvidenceRepositoryPort;
import com.incidentcommander.analysis.application.port.out.IncidentEventPublisherPort;
import com.incidentcommander.analysis.application.port.out.IncidentRepositoryPort;
import com.incidentcommander.analysis.domain.model.Incident;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.common.enums.AnalysisPriority;
import com.incidentcommander.common.enums.AnalysisType;
import com.incidentcommander.common.event.AIAnalysisRequestEvent;
import com.incidentcommander.common.event.IncidentDetectedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Central application service implementing all incident management use cases.
 *
 * <p>Coordinates the domain model, outbound persistence ports, and event-publishing
 * ports. All blocking JPA calls are wrapped with {@code Mono.fromCallable} and
 * subscribed on the bounded-elastic scheduler to avoid blocking the event loop.</p>
 */
@Service
public class IncidentManagementService implements
        CreateIncidentUseCase,
        GetIncidentUseCase,
        ListIncidentsUseCase,
        AcknowledgeIncidentUseCase,
        ResolveIncidentUseCase,
        TriggerAIAnalysisUseCase {

    private static final Logger log = LoggerFactory.getLogger(IncidentManagementService.class);

    /** How far back from detectedAt the telemetry window starts for AI analysis. */
    private static final Duration TELEMETRY_LOOKBACK = Duration.ofMinutes(5);

    private final IncidentRepositoryPort incidentRepository;
    private final EvidenceRepositoryPort evidenceRepository;
    private final IncidentEventPublisherPort eventPublisher;

    public IncidentManagementService(IncidentRepositoryPort incidentRepository,
                                     EvidenceRepositoryPort evidenceRepository,
                                     IncidentEventPublisherPort eventPublisher) {
        this.incidentRepository = incidentRepository;
        this.evidenceRepository = evidenceRepository;
        this.eventPublisher = eventPublisher;
    }

    // -------------------------------------------------------------------------
    // CreateIncidentUseCase
    // -------------------------------------------------------------------------

    @Override
    public Mono<Incident> create(DetectionResult result) {
        Incident incident = Incident.create(
                result.title(),
                result.severity(),
                result.primaryService(),
                result.affectedServices(),
                result.ruleName()
        );

        return incidentRepository.save(incident)
                .flatMap(saved -> publishDetectedEvent(saved).thenReturn(saved))
                .flatMap(saved -> publishAnalysisRequest(saved, AnalysisType.ROOT_CAUSE,
                        AnalysisPriority.HIGH, "system", List.of()).thenReturn(saved))
                .doOnSuccess(saved -> log.info("Created incident {} [{}] for service {}",
                        saved.getId(), saved.getSeverity(), saved.getPrimaryService()))
                .doOnError(ex -> log.error("Failed to create incident from rule {}: {}",
                        result.ruleName(), ex.getMessage(), ex));
    }

    // -------------------------------------------------------------------------
    // GetIncidentUseCase
    // -------------------------------------------------------------------------

    @Override
    public Mono<Incident> getById(UUID id) {
        return incidentRepository.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchElementException(
                        "Incident not found: " + id)));
    }

    // -------------------------------------------------------------------------
    // ListIncidentsUseCase
    // -------------------------------------------------------------------------

    @Override
    public Mono<Page<Incident>> list(IncidentFilter filter, Pageable pageable) {
        return incidentRepository.findAll(filter, pageable);
    }

    // -------------------------------------------------------------------------
    // AcknowledgeIncidentUseCase
    // -------------------------------------------------------------------------

    @Override
    public Mono<Incident> acknowledge(UUID id, String actorId) {
        return incidentRepository.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchElementException(
                        "Incident not found: " + id)))
                .flatMap(incident -> {
                    incident.acknowledge(actorId);
                    return incidentRepository.save(incident);
                })
                .doOnSuccess(i -> log.info("Incident {} acknowledged by {}", i.getId(), actorId));
    }

    // -------------------------------------------------------------------------
    // ResolveIncidentUseCase
    // -------------------------------------------------------------------------

    @Override
    public Mono<Incident> resolve(UUID id, String resolutionNotes, String actorId) {
        return incidentRepository.findById(id)
                .switchIfEmpty(Mono.error(new NoSuchElementException(
                        "Incident not found: " + id)))
                .flatMap(incident -> {
                    incident.resolve(resolutionNotes, actorId);
                    return incidentRepository.save(incident);
                })
                .doOnSuccess(i -> log.info("Incident {} resolved by {}", i.getId(), actorId));
    }

    // -------------------------------------------------------------------------
    // TriggerAIAnalysisUseCase
    // -------------------------------------------------------------------------

    @Override
    public Mono<UUID> triggerAnalysis(UUID incidentId,
                                      AnalysisType analysisType,
                                      AnalysisPriority priority,
                                      String requesterId,
                                      List<String> contextHints) {
        return incidentRepository.existsById(incidentId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new NoSuchElementException(
                                "Incident not found: " + incidentId));
                    }
                    return incidentRepository.findById(incidentId);
                })
                .flatMap(incident -> {
                    UUID requestId = UUID.randomUUID();
                    Instant windowStart = incident.getDetectedAt().minus(TELEMETRY_LOOKBACK);
                    Instant windowEnd = Instant.now();

                    AIAnalysisRequestEvent event = new AIAnalysisRequestEvent(
                            requestId,
                            incidentId,
                            analysisType,
                            priority,
                            new AIAnalysisRequestEvent.TelemetryWindow(windowStart, windowEnd),
                            requesterId,
                            contextHints
                    );

                    return eventPublisher.publishAIAnalysisRequest(event)
                            .thenReturn(requestId);
                })
                .doOnSuccess(requestId -> log.info(
                        "AI analysis request {} triggered for incident {} [{}/{}] by {}",
                        requestId, incidentId, analysisType, priority, requesterId));
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private Mono<Void> publishDetectedEvent(Incident incident) {
        IncidentDetectedEvent event = new IncidentDetectedEvent(
                incident.getId(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getDetectedAt(),
                incident.getDetectionRule(),
                incident.getAffectedServices(),
                incident.getPrimaryService(),
                incident.getDeploymentCorrelationId()
        );
        return eventPublisher.publishDetected(event)
                .doOnError(ex -> log.warn("Failed to publish IncidentDetectedEvent for {}: {}",
                        incident.getId(), ex.getMessage()));
    }

    private Mono<Void> publishAnalysisRequest(Incident incident,
                                               AnalysisType analysisType,
                                               AnalysisPriority priority,
                                               String requesterId,
                                               List<String> contextHints) {
        UUID requestId = UUID.randomUUID();
        Instant windowStart = incident.getDetectedAt().minus(TELEMETRY_LOOKBACK);
        Instant windowEnd = Instant.now();

        AIAnalysisRequestEvent event = new AIAnalysisRequestEvent(
                requestId,
                incident.getId(),
                analysisType,
                priority,
                new AIAnalysisRequestEvent.TelemetryWindow(windowStart, windowEnd),
                requesterId,
                contextHints
        );
        return eventPublisher.publishAIAnalysisRequest(event)
                .doOnError(ex -> log.warn("Failed to publish AIAnalysisRequestEvent for {}: {}",
                        incident.getId(), ex.getMessage()));
    }
}
