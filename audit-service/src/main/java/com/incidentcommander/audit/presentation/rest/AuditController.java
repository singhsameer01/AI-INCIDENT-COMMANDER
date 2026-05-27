package com.incidentcommander.audit.presentation.rest;

import com.incidentcommander.audit.application.service.AuditService;
import com.incidentcommander.audit.domain.model.AuditRecord;
import com.incidentcommander.audit.presentation.dto.AuditRecordResponse;
import com.incidentcommander.common.dto.PagedResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * REST endpoint for querying the audit trail.
 */
@Tag(name = "Audit", description = "Tamper-evident audit trail")
@RestController
@RequestMapping(value = "/audit", produces = MediaType.APPLICATION_JSON_VALUE)
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * Query audit records with optional filter criteria.
     *
     * @param actorId      filter by actor (optional)
     * @param eventType    filter by event type (optional)
     * @param resourceType filter by resource type (optional)
     * @param from         ISO-8601 instant lower bound, inclusive (optional)
     * @param to           ISO-8601 instant upper bound, inclusive (optional)
     * @param page         zero-based page index (default 0)
     * @param size         page size, max 100 (default 20)
     */
    @Operation(summary = "Query audit records with filters")
    @GetMapping
    public Mono<PagedResponseDto<AuditRecordResponse>> getAuditRecords(
            @RequestParam(required = false) String actorId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        // Clamp size to maximum of 100
        int effectiveSize = Math.min(size, 100);

        Instant fromInstant = null;
        try {
            fromInstant = from != null ? Instant.parse(from) : null;
        } catch (DateTimeParseException e) {
            return Mono.error(new IllegalArgumentException(
                    "Invalid 'from' date format. Use ISO-8601 (e.g., 2024-01-01T00:00:00Z)"));
        }

        Instant toInstant = null;
        try {
            toInstant = to != null ? Instant.parse(to) : null;
        } catch (DateTimeParseException e) {
            return Mono.error(new IllegalArgumentException(
                    "Invalid 'to' date format. Use ISO-8601 (e.g., 2024-01-01T00:00:00Z)"));
        }

        return auditService.query(actorId, eventType, resourceType,
                        fromInstant, toInstant, page, effectiveSize)
                .map(this::toResponse)
                .collectList()
                .map(records -> buildPagedResponse(records, page, effectiveSize));
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    private AuditRecordResponse toResponse(AuditRecord record) {
        return new AuditRecordResponse(
                record.getId(),
                record.getEventType(),
                record.getActorId(),
                record.getActorRole(),
                record.getAction(),
                record.getResourceType(),
                record.getResourceId(),
                record.getIncidentId(),
                record.getOccurredAt(),
                record.getRecordHash(),
                record.getPrevRecordHash());
    }

    private PagedResponseDto<AuditRecordResponse> buildPagedResponse(
            List<AuditRecordResponse> records, int page, int size) {
        // Total-elements estimation: if we received a full page, there may be more.
        // Exact count is available via countByFilters but skipped here for simplicity;
        // callers should use the content size and 'last' flag for pagination.
        boolean last = records.size() < size;
        int totalPages = last ? page + 1 : page + 2; // conservative upper bound
        long totalElements = (long) page * size + records.size();
        return new PagedResponseDto<>(records, page, size, totalElements, totalPages, last);
    }
}
