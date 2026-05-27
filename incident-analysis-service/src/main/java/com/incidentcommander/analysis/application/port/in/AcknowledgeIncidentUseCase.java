package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.analysis.domain.model.Incident;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Use case for acknowledging an open incident, transitioning it to INVESTIGATING.
 */
public interface AcknowledgeIncidentUseCase {

    /**
     * Acknowledges the incident identified by {@code id} on behalf of {@code actorId}.
     *
     * @param id      incident identifier
     * @param actorId identifier of the person or system acknowledging the incident
     * @return the updated {@link Incident}
     */
    Mono<Incident> acknowledge(UUID id, String actorId);
}
