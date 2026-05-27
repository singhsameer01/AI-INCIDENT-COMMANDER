package com.incidentcommander.analysis.presentation.dto;

import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Lightweight incident summary suitable for list views and status updates.
 */
public record IncidentSummaryResponse(
        UUID id,
        String title,
        IncidentSeverity severity,
        IncidentStatus status,
        String primaryService,
        List<String> affectedServices,
        String detectionRule,
        Instant detectedAt
) {}
