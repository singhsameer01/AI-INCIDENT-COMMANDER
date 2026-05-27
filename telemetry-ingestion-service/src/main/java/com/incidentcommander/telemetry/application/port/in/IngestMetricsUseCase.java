package com.incidentcommander.telemetry.application.port.in;

import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import com.incidentcommander.telemetry.presentation.dto.MetricIngestionRequest;
import reactor.core.publisher.Mono;

/**
 * Inbound port for metric batch ingestion.
 */
public interface IngestMetricsUseCase {

    /**
     * Accepts a validated batch of metric data points, normalizes them, and publishes
     * each point to the downstream message broker.
     *
     * @param request       validated batch of raw metric data points
     * @param correlationId client-supplied or gateway-generated request identifier
     * @return a {@link Mono} that emits the ingestion acknowledgement on success
     */
    Mono<IngestionResponse> ingestMetrics(MetricIngestionRequest request, String correlationId);
}
