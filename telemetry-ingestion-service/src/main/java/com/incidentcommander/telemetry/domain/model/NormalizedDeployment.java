package com.incidentcommander.telemetry.domain.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NormalizedDeployment(
        String deploymentId,
        String serviceName,
        String version,
        String namespace,
        Instant deployedAt,
        String deployedBy,
        boolean rollback,
        String previousVersion,
        Instant ingestedAt
) {}
