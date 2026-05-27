package com.incidentcommander.analysis.presentation.rest;

import com.incidentcommander.analysis.application.port.in.*;
import com.incidentcommander.analysis.domain.model.Incident;
import com.incidentcommander.analysis.presentation.dto.*;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * REST controller exposing incident lifecycle operations.
 *
 * <p>All endpoints require authentication. Role-based restrictions are enforced
 * with {@code @PreAuthorize} at the method level.</p>
 */
@Tag(name = "Incidents", description = "Incident lifecycle management")
@RestController
@RequestMapping("/incidents")
@PreAuthorize("isAuthenticated()")
public class IncidentController {

    private final ListIncidentsUseCase listIncidentsUseCase;
    private final GetIncidentUseCase getIncidentUseCase;
    private final AcknowledgeIncidentUseCase acknowledgeIncidentUseCase;
    private final ResolveIncidentUseCase resolveIncidentUseCase;

    public IncidentController(ListIncidentsUseCase listIncidentsUseCase,
                               GetIncidentUseCase getIncidentUseCase,
                               AcknowledgeIncidentUseCase acknowledgeIncidentUseCase,
                               ResolveIncidentUseCase resolveIncidentUseCase) {
        this.listIncidentsUseCase = listIncidentsUseCase;
        this.getIncidentUseCase = getIncidentUseCase;
        this.acknowledgeIncidentUseCase = acknowledgeIncidentUseCase;
        this.resolveIncidentUseCase = resolveIncidentUseCase;
    }

    /**
     * GET /incidents — Returns a paginated, filtered list of incidents.
     */
    @Operation(summary = "List incidents", description = "Returns paginated incidents with optional filtering")
    @GetMapping
    public Mono<ResponseEntity<PagedIncidentResponse>> listIncidents(
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "detectedAt,desc") String sort) {

        IncidentFilter filter = new IncidentFilter(severity, status, service, from, to);
        Pageable pageable = buildPageable(page, size, sort);

        return listIncidentsUseCase.list(filter, pageable)
                .map(this::toPagedResponse)
                .map(ResponseEntity::ok);
    }

    /**
     * GET /incidents/{id} — Returns the full detail of a single incident.
     */
    @Operation(summary = "Get incident details")
    @GetMapping("/{id}")
    public Mono<ResponseEntity<IncidentDetailResponse>> getIncident(@PathVariable UUID id) {
        return getIncidentUseCase.getById(id)
                .map(this::toDetailResponse)
                .map(ResponseEntity::ok);
    }

    /**
     * POST /incidents/{id}/acknowledge — Transitions the incident to INVESTIGATING.
     * Requires SRE, ADMIN, or DEVELOPER role.
     */
    @Operation(summary = "Acknowledge incident")
    @PostMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('SRE','ADMIN','DEVELOPER')")
    public Mono<ResponseEntity<IncidentSummaryResponse>> acknowledgeIncident(
            @PathVariable UUID id,
            Authentication authentication) {

        String actorId = authentication.getName();
        return acknowledgeIncidentUseCase.acknowledge(id, actorId)
                .map(this::toSummaryResponse)
                .map(ResponseEntity::ok);
    }

    /**
     * POST /incidents/{id}/resolve — Resolves the incident.
     * Requires SRE or ADMIN role.
     */
    @Operation(summary = "Resolve incident")
    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('SRE','ADMIN')")
    public Mono<ResponseEntity<IncidentSummaryResponse>> resolveIncident(
            @PathVariable UUID id,
            @RequestBody @Validated ResolveRequest request,
            Authentication authentication) {

        String actorId = authentication.getName();
        return resolveIncidentUseCase.resolve(id, request.resolutionNotes(), actorId)
                .map(this::toSummaryResponse)
                .map(ResponseEntity::ok);
    }

    // -------------------------------------------------------------------------
    // Private mapping helpers
    // -------------------------------------------------------------------------

    private PagedIncidentResponse toPagedResponse(Page<Incident> page) {
        List<IncidentSummaryResponse> summaries = page.getContent().stream()
                .map(this::toSummaryResponse)
                .toList();
        return new PagedIncidentResponse(
                summaries,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    private IncidentSummaryResponse toSummaryResponse(Incident incident) {
        return new IncidentSummaryResponse(
                incident.getId(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getPrimaryService(),
                incident.getAffectedServices(),
                incident.getDetectionRule(),
                incident.getDetectedAt()
        );
    }

    private IncidentDetailResponse toDetailResponse(Incident incident) {
        return new IncidentDetailResponse(
                incident.getId(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getDetectedAt(),
                incident.getAcknowledgedAt(),
                incident.getResolvedAt(),
                incident.getClosedAt(),
                incident.getPrimaryService(),
                incident.getAffectedServices(),
                incident.getDetectionRule(),
                incident.getDeploymentCorrelationId(),
                incident.getAssignedTo(),
                incident.getTags(),
                incident.getCreatedAt(),
                incident.getUpdatedAt(),
                List.of(), // Evidence summaries loaded separately if needed
                null       // Latest analysis placeholder
        );
    }

    private Pageable buildPageable(int page, int size, String sortParam) {
        // sortParam format: "field,direction" e.g. "detectedAt,desc"
        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        Sort.Direction direction = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return PageRequest.of(page, Math.min(size, 100), Sort.by(direction, field));
    }
}
