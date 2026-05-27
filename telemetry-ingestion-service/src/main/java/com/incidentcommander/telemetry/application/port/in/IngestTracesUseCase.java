package com.incidentcommander.telemetry.application.port.in;

import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import com.incidentcommander.telemetry.presentation.dto.TraceIngestionRequest;
import reactor.core.publisher.Mono;

/**
 * Inbound port for distributed trace span ingestion.
 */
public interface IngestTracesUseCase {

    /**
     * Accepts a validated batch of trace spans, normalizes them, and publishes
     * each span to the downstream message broker.
     *
     * @param request       validated batch of raw trace spans
     * @param correlationId client-supplied or gateway-generated request identifier
     * @return a {@link Mono} that emits the ingestion acknowledgement on success
     */
    Mono<IngestionResponse> ingestTraces(TraceIngestionRequest request, String correlationId);
}
