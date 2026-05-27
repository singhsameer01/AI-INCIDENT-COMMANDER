package com.incidentcommander.remediation.infrastructure.executor.kubernetes;

import com.incidentcommander.common.exception.RemediationException;
import com.incidentcommander.remediation.application.port.out.KubernetesExecutorPort;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class KubernetesRemediationExecutor implements KubernetesExecutorPort {

    private static final Logger log = LoggerFactory.getLogger(KubernetesRemediationExecutor.class);

    private final KubernetesClient kubernetesClient;

    public KubernetesRemediationExecutor(KubernetesClient kubernetesClient) {
        this.kubernetesClient = kubernetesClient;
    }

    @Override
    public Mono<String> restartPod(String namespace, String podName) {
        return Mono.fromCallable(() -> {
                    log.info("Restarting deployment {} in namespace {}", podName, namespace);
                    kubernetesClient.apps().deployments()
                            .inNamespace(namespace)
                            .withName(podName)
                            .rolling().restart();
                    return "Deployment " + podName + " in namespace " + namespace + " restarted successfully";
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(ex -> new RemediationException(
                        "Failed to restart deployment " + podName + " in namespace " + namespace
                        + ": " + ex.getMessage(), ex));
    }

    @Override
    public Mono<String> scaleDeployment(String namespace, String deploymentName, int replicas) {
        return Mono.fromCallable(() -> {
                    log.info("Scaling deployment {} in namespace {} to {} replicas",
                            deploymentName, namespace, replicas);
                    kubernetesClient.apps().deployments()
                            .inNamespace(namespace)
                            .withName(deploymentName)
                            .scale(replicas);
                    return "Deployment " + deploymentName + " in namespace " + namespace
                            + " scaled to " + replicas + " replicas";
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(ex -> new RemediationException(
                        "Failed to scale deployment " + deploymentName + " in namespace " + namespace
                        + ": " + ex.getMessage(), ex));
    }

    @Override
    public Mono<String> rollbackDeployment(String namespace, String deploymentName) {
        return Mono.fromCallable(() -> {
                    log.info("Rolling back deployment {} in namespace {}", deploymentName, namespace);
                    kubernetesClient.apps().deployments()
                            .inNamespace(namespace)
                            .withName(deploymentName)
                            .rolling().undo();
                    return "Deployment " + deploymentName + " in namespace " + namespace
                            + " rolled back successfully";
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorMap(ex -> new RemediationException(
                        "Failed to rollback deployment " + deploymentName + " in namespace " + namespace
                        + ": " + ex.getMessage(), ex));
    }

    @Override
    public Mono<String> pauseKafkaConsumer(String namespace, String deploymentName) {
        log.info("Pausing Kafka consumer deployment {} in namespace {} by scaling to 0",
                deploymentName, namespace);
        return scaleDeployment(namespace, deploymentName, 0)
                .map(result -> "Kafka consumer " + deploymentName + " in namespace " + namespace
                        + " paused (scaled to 0)");
    }
}
