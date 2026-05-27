package com.incidentcommander.analysis.infrastructure.detection.rules;

import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionResult;
import com.incidentcommander.analysis.infrastructure.detection.engine.DetectionRule;
import com.incidentcommander.common.enums.IncidentSeverity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Fires when errors are occurring AND a recent deployment is correlated with the
 * affected service, suggesting the deployment introduced a regression.
 */
@Component
public class DeploymentErrorCorrelationRule implements DetectionRule {

    @Override
    public String getName() {
        return "DeploymentErrorCorrelationRule";
    }

    @Override
    public Optional<DetectionResult> evaluate(DetectionContext context) {
        boolean hasErrors = context.errorCount() > 0;
        boolean hasRecentDeployment = context.deploymentId() != null
                && !context.deploymentId().isBlank();

        if (hasErrors && hasRecentDeployment) {
            return Optional.of(new DetectionResult(
                    getName(),
                    IncidentSeverity.P1,
                    "Deployment regression detected in " + context.serviceName(),
                    context.serviceName(),
                    List.of(context.serviceName()),
                    String.format("Errors detected in service %s following deployment %s — potential regression",
                            context.serviceName(), context.deploymentId())
            ));
        }
        return Optional.empty();
    }
}
