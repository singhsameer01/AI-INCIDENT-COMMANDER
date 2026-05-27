package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.analysis.domain.model.Incident;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import reactor.core.publisher.Mono;

/**
 * Use case for creating a new incident from a detection engine result.
 */
public interface CreateIncidentUseCase {

    /**
     * Creates, persists and publishes a new incident derived from the given
     * detection result.
     *
     * @param result the detection result that triggered incident creation
     * @return the persisted {@link Incident}
     */
    Mono<Incident> create(DetectionResult result);
}
