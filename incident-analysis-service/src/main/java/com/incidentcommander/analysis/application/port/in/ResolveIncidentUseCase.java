package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.analysis.domain.model.Incident;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Use case for resolving an incident.
 */
public interface ResolveIncidentUseCase {

    /**
     * Resolves the incident identified by {@code id}.
     *
     * @param id              incident identifier
     * @param resolutionNotes free-text notes describing how the incident was resolved
     * @param actorId         identifier of the person or system resolving the incident
     * @return the updated {@link Incident}
     */
    Mono<Incident> resolve(UUID id, String resolutionNotes, String actorId);
}
