package com.incidentcommander.common.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.incidentcommander.common.enums.ActionType;

import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RemediationRequestEvent(
        UUID remediationId,
        UUID incidentId,
        ActionType actionType,
        String targetResource,
        String namespace,
        Map<String, String> parameters,
        String requestedBy,
        String reason
) {}
