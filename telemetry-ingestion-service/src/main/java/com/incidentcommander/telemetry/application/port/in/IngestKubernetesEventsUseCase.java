package com.incidentcommander.telemetry.application.port.in;

import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import com.incidentcommander.telemetry.presentation.dto.KubernetesEventWebhookRequest;
import reactor.core.publisher.Mono;

/**
 * Inbound port for Kubernetes cluster event ingestion via webhook.
 */
public interface IngestKubernetesEventsUseCase {

    /**
     * Accepts a validated Kubernetes event webhook payload, normalizes it, and
     * publishes the event to the downstream message broker.
     *
     * @param request       validated Kubernetes event webhook payload
     * @param correlationId client-supplied or gateway-generated request identifier
     * @return a {@link Mono} that emits the ingestion acknowledgement on success
     */
    Mono<IngestionResponse> ingestKubernetesEvents(KubernetesEventWebhookRequest request, String correlationId);
}
