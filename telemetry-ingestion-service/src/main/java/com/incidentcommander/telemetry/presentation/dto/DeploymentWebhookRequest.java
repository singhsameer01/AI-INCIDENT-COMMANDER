package com.incidentcommander.telemetry.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;

/**
 * Webhook payload describing a service deployment event.
 * {@code deployedAt} accepts an ISO-8601 string or epoch-milliseconds.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DeploymentWebhookRequest(
        @NotBlank(message = "deploymentId must not be blank")
        String deploymentId,

        @NotBlank(message = "serviceName must not be blank")
        String serviceName,

        @NotBlank(message = "version must not be blank")
        String version,

        String namespace,
        String deployedAt,
        String deployedBy,
        boolean rollback,
        String previousVersion
) {}
