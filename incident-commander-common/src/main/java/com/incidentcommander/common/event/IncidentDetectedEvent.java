package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentDetectedEvent(
        UUID incidentId,
        String title,
        IncidentSeverity severity,
        IncidentStatus status,
        Instant detectedAt,
        String detectionRule,
        List<String> affectedServices,
        String primaryService,
        String deploymentCorrelationId
) {}
