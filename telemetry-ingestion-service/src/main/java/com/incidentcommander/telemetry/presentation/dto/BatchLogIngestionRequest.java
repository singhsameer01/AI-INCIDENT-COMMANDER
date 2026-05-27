package com.incidentcommander.telemetry.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Wraps a batch of log entries for a single ingestion request.
 * Between 1 and 1 000 entries are accepted per call.
 */
public record BatchLogIngestionRequest(
        @NotNull(message = "logs list must not be null")
        @Size(min = 1, max = 1000, message = "logs list must contain between 1 and 1000 entries")
        @Valid
        List<LogEntryDto> logs
) {}
