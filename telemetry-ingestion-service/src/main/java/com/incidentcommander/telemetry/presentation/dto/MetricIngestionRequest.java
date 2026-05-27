package com.incidentcommander.telemetry.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Wraps a batch of metric data points for a single ingestion request.
 */
public record MetricIngestionRequest(
        @NotNull(message = "metrics list must not be null")
        @NotEmpty(message = "metrics list must not be empty")
        @Valid
        List<MetricDataPointDto> metrics
) {}
