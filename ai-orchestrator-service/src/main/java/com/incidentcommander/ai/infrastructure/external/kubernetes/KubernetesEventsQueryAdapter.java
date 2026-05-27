package com.incidentcommander.ai.infrastructure.external.kubernetes;

import com.incidentcommander.ai.application.port.out.K8sEventsQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Outbound adapter for querying Kubernetes events.
 *
 * <p>A full implementation would use the Kubernetes Java client (fabric8 or official)
 * to list events filtered by namespace, involved object name, and time range.
 * This stub returns a placeholder to allow the service to start without a live K8s cluster.</p>
 */
@Component
public class KubernetesEventsQueryAdapter implements K8sEventsQueryPort {

    private static final Logger log = LoggerFactory.getLogger(KubernetesEventsQueryAdapter.class);

    @Override
    public Mono<String> queryEvents(String namespace, String serviceName, Instant from, Instant to) {
        log.debug("Querying K8s events namespace={} service={}", namespace, serviceName);
        // TODO: integrate fabric8 KubernetesClient to fetch real events
        return Mono.just("kubernetes events unavailable");
    }
}
