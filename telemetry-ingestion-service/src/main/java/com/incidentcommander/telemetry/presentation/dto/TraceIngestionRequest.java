package com.incidentcommander.telemetry.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Wraps a batch of trace spans for a single ingestion request.
 */
public record TraceIngestionRequest(
        @NotNull(message = "spans list must not be null")
        @NotEmpty(message = "spans list must not be empty")
        @Valid
        List<SpanDto> spans
) {}
