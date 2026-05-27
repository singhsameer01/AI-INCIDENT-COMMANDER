package com.incidentcommander.remediation.application.port.in;

import com.incidentcommander.remediation.domain.model.ApprovalRequest;
import reactor.core.publisher.Mono;

public interface ApproveRemediationUseCase {

    Mono<ApprovalRequest> approve(
            String remediationId,
            String approverId,
            boolean approved,
            String comment);
}
