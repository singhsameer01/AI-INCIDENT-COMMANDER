package com.incidentcommander.analysis.presentation.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * Request body for the resolve incident endpoint.
 */
public record ResolveRequest(
        @NotBlank(message = "Resolution notes must not be blank")
        String resolutionNotes,

        String rootCauseConfirmed,

        List<String> preventionActions
) {}
