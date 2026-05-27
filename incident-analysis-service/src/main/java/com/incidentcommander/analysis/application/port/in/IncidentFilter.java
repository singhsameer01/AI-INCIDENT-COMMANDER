package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;

/**
 * Immutable filter criteria for querying incidents.
 * All fields are optional; a {@code null} value means "no filter on this field".
 */
public record IncidentFilter(
        IncidentSeverity severity,
        IncidentStatus status,
        String service,
        Instant from,
        Instant to
) {
    /** Convenience factory that returns an unconstrained filter. */
    public static IncidentFilter unfiltered() {
        return new IncidentFilter(null, null, null, null, null);
    }
}
