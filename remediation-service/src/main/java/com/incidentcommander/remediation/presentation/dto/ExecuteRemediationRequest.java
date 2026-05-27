package com.incidentcommander.remediation.presentation.dto;

import com.incidentcommander.common.enums.ActionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record ExecuteRemediationRequest(
        @NotBlank(message = "Incident ID must not be blank")
        String incidentId,

        @NotNull(message = "Action type must not be null")
        ActionType actionType,

        @NotBlank(message = "Target resource must not be blank")
        String targetResource,

        @NotBlank(message = "Namespace must not be blank")
        String namespace,

        Map<String, String> parameters,

        @NotBlank(message = "Requested by must not be blank")
        String requestedBy,

        String reason
) {}
