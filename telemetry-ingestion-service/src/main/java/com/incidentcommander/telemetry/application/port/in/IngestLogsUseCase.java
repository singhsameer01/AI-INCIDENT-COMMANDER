package com.incidentcommander.telemetry.application.port.in;

import com.incidentcommander.telemetry.presentation.dto.BatchLogIngestionRequest;
import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import reactor.core.publisher.Mono;

/**
 * Inbound port for log batch ingestion.
 */
public interface IngestLogsUseCase {

    /**
     * Accepts a validated batch of log entries, normalizes them, and publishes
     * each entry to the downstream message broker.
     *
     * @param request       validated batch of raw log entries
     * @param correlationId client-supplied or gateway-generated request identifier
     * @return a {@link Mono} that emits the ingestion acknowledgement on success
     */
    Mono<IngestionResponse> ingestLogs(BatchLogIngestionRequest request, String correlationId);
}
