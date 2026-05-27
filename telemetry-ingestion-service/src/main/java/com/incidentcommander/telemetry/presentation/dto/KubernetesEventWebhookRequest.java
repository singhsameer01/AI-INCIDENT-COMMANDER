package com.incidentcommander.telemetry.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;

/**
 * Webhook payload describing a Kubernetes cluster event.
 * Time fields accept ISO-8601 strings or epoch-milliseconds.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record KubernetesEventWebhookRequest(
        @NotBlank(message = "namespace must not be blank")
        String namespace,

        @NotBlank(message = "kind must not be blank")
        String kind,

        @NotBlank(message = "name must not be blank")
        String name,

        String reason,
        String message,
        String type,
        String firstTime,
        String lastTime,
        Integer count
) {}
