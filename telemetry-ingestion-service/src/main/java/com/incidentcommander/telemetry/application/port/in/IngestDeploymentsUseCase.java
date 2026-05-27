package com.incidentcommander.telemetry.application.port.in;

import com.incidentcommander.telemetry.presentation.dto.DeploymentWebhookRequest;
import com.incidentcommander.telemetry.presentation.dto.IngestionResponse;
import reactor.core.publisher.Mono;

/**
 * Inbound port for deployment event ingestion via webhook.
 */
public interface IngestDeploymentsUseCase {

    /**
     * Accepts a validated deployment webhook payload, normalizes it, and publishes
     * the deployment event to the downstream message broker.
     *
     * @param request       validated deployment webhook payload
     * @param correlationId client-supplied or gateway-generated request identifier
     * @return a {@link Mono} that emits the ingestion acknowledgement on success
     */
    Mono<IngestionResponse> ingestDeployment(DeploymentWebhookRequest request, String correlationId);
}
