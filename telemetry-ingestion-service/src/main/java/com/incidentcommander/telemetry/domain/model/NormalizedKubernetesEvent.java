package com.incidentcommander.telemetry.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NormalizedKubernetesEvent(
        String namespace,
        String kind,
        String name,
        String reason,
        String message,
        String type,
        Instant firstTime,
        Instant lastTime,
        Integer count,
        Instant ingestedAt
) {}
