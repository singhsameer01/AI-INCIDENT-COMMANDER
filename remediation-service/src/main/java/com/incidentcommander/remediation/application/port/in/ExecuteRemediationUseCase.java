package com.incidentcommander.remediation.application.port.in;

import com.incidentcommander.common.enums.ActionType;
import com.incidentcommander.remediation.domain.model.RemediationAction;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface ExecuteRemediationUseCase {

    Mono<RemediationAction> execute(
            String incidentId,
            ActionType actionType,
            String targetResource,
            String namespace,
            Map<String, String> parameters,
            String requestedBy,
            String reason);
}
