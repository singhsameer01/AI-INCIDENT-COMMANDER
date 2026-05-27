package com.incidentcommander.remediation.application.port.in;

import com.incidentcommander.remediation.domain.model.RemediationAction;
import reactor.core.publisher.Mono;

public interface GetRemediationUseCase {

    Mono<RemediationAction> getById(String id);
}
