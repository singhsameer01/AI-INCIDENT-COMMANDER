package com.incidentcommander.remediation.infrastructure.metrics;

import io.micrometer.core.instrument.*;
import org.springframework.stereotype.Component;

@Component
public class RemediationMetrics {
    private final Counter remediationsTotal;
    private final Counter remediationsExecuted;
    private final Counter remediationsFailed;
    private final Counter approvalsGranted;
    private final Counter approvalsRejected;
    private final Timer executionDuration;

    public RemediationMetrics(MeterRegistry registry) {
        this.remediationsTotal = Counter.builder("remediation.total")
                .description("Total remediation actions requested").register(registry);
        this.remediationsExecuted = Counter.builder("remediation.executed")
                .description("Remediation actions successfully executed").register(registry);
        this.remediationsFailed = Counter.builder("remediation.failed")
                .description("Remediation actions that failed").register(registry);
        this.approvalsGranted = Counter.builder("remediation.approvals")
                .tag("decision", "granted").register(registry);
        this.approvalsRejected = Counter.builder("remediation.approvals")
                .tag("decision", "rejected").register(registry);
        this.executionDuration = Timer.builder("remediation.execution.duration")
                .description("Kubernetes remediation execution duration").register(registry);
    }

    public void remediationRequested() { remediationsTotal.increment(); }
    public void remediationExecuted() { remediationsExecuted.increment(); }
    public void remediationFailed() { remediationsFailed.increment(); }
    public void approvalGranted() { approvalsGranted.increment(); }
    public void approvalRejected() { approvalsRejected.increment(); }
    public Timer getExecutionDuration() { return executionDuration; }
}
