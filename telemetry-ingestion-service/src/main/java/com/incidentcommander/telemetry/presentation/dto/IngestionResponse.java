package com.incidentcommander.telemetry.presentation.dto;

import java.time.Instant;

/**
 * Standard response envelope returned by all ingestion endpoints.
 *
 * @param accepted      whether the batch was accepted for processing
 * @param count         number of items accepted in this request
 * @param correlationId client-supplied or server-generated correlation identifier
 * @param processedAt   server timestamp at which ingestion was acknowledged
 */
public record IngestionResponse(
        boolean accepted,
        int count,
        String correlationId,
        Instant processedAt
) {}
