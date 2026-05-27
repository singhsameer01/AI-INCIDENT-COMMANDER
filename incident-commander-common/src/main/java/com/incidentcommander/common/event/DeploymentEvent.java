package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DeploymentEvent(
        String deploymentId,
        String serviceName,
        String version,
        String namespace,
        Instant deployedAt,
        String deployedBy,
        boolean isRollback,
        String previousVersion
) {}
