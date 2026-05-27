package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record IncidentStatusChangedEvent(
        UUID incidentId,
        IncidentStatus previousStatus,
        IncidentStatus newStatus,
        String actorId,
        Instant changedAt
) {}
