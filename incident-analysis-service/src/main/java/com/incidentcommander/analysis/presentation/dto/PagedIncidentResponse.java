package com.incidentcommander.analysis.presentation.dto;

import java.util.List;

/**
 * Paginated wrapper for incident summary responses.
 */
public record PagedIncidentResponse(
        List<IncidentSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
