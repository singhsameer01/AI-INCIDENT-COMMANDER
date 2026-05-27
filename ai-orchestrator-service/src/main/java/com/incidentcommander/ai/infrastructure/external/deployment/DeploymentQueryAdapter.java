package com.incidentcommander.ai.infrastructure.external.deployment;

import com.incidentcommander.ai.application.port.out.DeploymentQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Outbound adapter for querying deployment history.
 *
 * <p>A full implementation would query a deployment tracking system (ArgoCD, Spinnaker,
 * or a custom deployment events table) for recent changes to the given service.
 * This stub returns a placeholder to allow the service to start without a live deployment store.</p>
 */
@Component
public class DeploymentQueryAdapter implements DeploymentQueryPort {

    private static final Logger log = LoggerFactory.getLogger(DeploymentQueryAdapter.class);

    @Override
    public Mono<String> queryRecentDeployments(String serviceName, Instant from, Instant to) {
        log.debug("Querying recent deployments for service={}", serviceName);
        // TODO: integrate with deployment tracking system (ArgoCD / Spinnaker / custom table)
        return Mono.just("deployment history unavailable");
    }
}
