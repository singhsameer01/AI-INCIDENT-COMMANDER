package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.analysis.domain.model.Incident;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Use case for retrieving a single incident by its identifier.
 */
public interface GetIncidentUseCase {

    /**
     * Returns the incident with the given id or an error signal if not found.
     *
     * @param id incident identifier
     * @return the matching {@link Incident}
     */
    Mono<Incident> getById(UUID id);
}
