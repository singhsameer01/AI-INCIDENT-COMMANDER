package com.incidentcommander.remediation.application.port.in;

import com.incidentcommander.remediation.domain.model.RemediationAction;
import reactor.core.publisher.Flux;

public interface ListRemediationsUseCase {

    Flux<RemediationAction> listByIncident(String incidentId);

    Flux<RemediationAction> listPendingApproval();
}
