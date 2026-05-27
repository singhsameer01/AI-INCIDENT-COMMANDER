package com.incidentcommander.analysis.application.port.in;

import com.incidentcommander.analysis.domain.model.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;

/**
 * Use case for retrieving a filtered, paginated list of incidents.
 */
public interface ListIncidentsUseCase {

    /**
     * Returns a page of incidents matching the supplied filter and pagination criteria.
     *
     * @param filter   field-level filter criteria (nulls mean no filter)
     * @param pageable page and sort specification
     * @return a page of matching {@link Incident} objects
     */
    Mono<Page<Incident>> list(IncidentFilter filter, Pageable pageable);
}
