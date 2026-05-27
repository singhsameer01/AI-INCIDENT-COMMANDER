package com.incidentcommander.telemetry.infrastructure.messaging.kafka.producer;

import com.incidentcommander.common.kafka.KafkaTopics;
import com.incidentcommander.telemetry.application.port.out.TelemetryPublisherPort;
import com.incidentcommander.telemetry.domain.model.NormalizedDeployment;
import com.incidentcommander.telemetry.domain.model.NormalizedKubernetesEvent;
import com.incidentcommander.telemetry.domain.model.NormalizedLog;
import com.incidentcommander.telemetry.domain.model.NormalizedMetric;
import com.incidentcommander.telemetry.domain.model.NormalizedTrace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka-backed implementation of {@link TelemetryPublisherPort}.
 *
 * <p>Each {@code publish*} method converts the {@link CompletableFuture} returned by
 * {@link KafkaTemplate#send} into a {@link Mono} via {@link Mono#fromFuture}. Any
 * broker or serialization error is propagated as a reactive error signal so that
 * upstream operators can handle or log failures.
 */
@Component
public class TelemetryKafkaProducer implements TelemetryPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(TelemetryKafkaProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public TelemetryKafkaProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // -----------------------------------------------------------------------
    // TelemetryPublisherPort
    // -----------------------------------------------------------------------

    @Override
    public Mono<Void> publishLog(NormalizedLog logRecord) {
        String key = logRecord.serviceName();
        return send(KafkaTopics.LOGS_RAW, key, logRecord)
                .doOnSuccess(r -> log.debug("Published log: topic={} key={} offset={}",
                        KafkaTopics.LOGS_RAW, key, offsetOf(r)))
                .doOnError(e -> log.error("Failed to publish log: topic={} key={}", KafkaTopics.LOGS_RAW, key, e))
                .then();
    }

    @Override
    public Mono<Void> publishMetric(NormalizedMetric metric) {
        String key = metric.serviceName() + "#" + metric.metricName();
        return send(KafkaTopics.METRICS_RAW, key, metric)
                .doOnSuccess(r -> log.debug("Published metric: topic={} key={} offset={}",
                        KafkaTopics.METRICS_RAW, key, offsetOf(r)))
                .doOnError(e -> log.error("Failed to publish metric: topic={} key={}", KafkaTopics.METRICS_RAW, key, e))
                .then();
    }

    @Override
    public Mono<Void> publishTrace(NormalizedTrace trace) {
        String key = trace.traceId();
        return send(KafkaTopics.TRACES_RAW, key, trace)
                .doOnSuccess(r -> log.debug("Published trace: topic={} key={} offset={}",
                        KafkaTopics.TRACES_RAW, key, offsetOf(r)))
                .doOnError(e -> log.error("Failed to publish trace: topic={} key={}", KafkaTopics.TRACES_RAW, key, e))
                .then();
    }

    @Override
    public Mono<Void> publishDeployment(NormalizedDeployment deployment) {
        String key = deployment.serviceName();
        return send(KafkaTopics.DEPLOYMENTS_EVENTS, key, deployment)
                .doOnSuccess(r -> log.debug("Published deployment: topic={} key={} offset={}",
                        KafkaTopics.DEPLOYMENTS_EVENTS, key, offsetOf(r)))
                .doOnError(e -> log.error("Failed to publish deployment: topic={} key={}", KafkaTopics.DEPLOYMENTS_EVENTS, key, e))
                .then();
    }

    @Override
    public Mono<Void> publishKubernetesEvent(NormalizedKubernetesEvent event) {
        String key = event.namespace();
        return send(KafkaTopics.KUBERNETES_EVENTS, key, event)
                .doOnSuccess(r -> log.debug("Published k8s event: topic={} key={} offset={}",
                        KafkaTopics.KUBERNETES_EVENTS, key, offsetOf(r)))
                .doOnError(e -> log.error("Failed to publish k8s event: topic={} key={}", KafkaTopics.KUBERNETES_EVENTS, key, e))
                .then();
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Wraps {@link KafkaTemplate#send} in a {@link Mono} so that the reactive
     * pipeline can subscribe to the broker acknowledgement.
     */
    private Mono<SendResult<String, Object>> send(String topic, String key, Object payload) {
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, payload);
        return Mono.fromFuture(future)
                .onErrorMap(ex -> new KafkaPublishException(
                        "Failed to send message to topic [" + topic + "] with key [" + key + "]", ex));
    }

    private long offsetOf(SendResult<String, Object> result) {
        return result != null && result.getRecordMetadata() != null
                ? result.getRecordMetadata().offset()
                : -1L;
    }

    // -----------------------------------------------------------------------
    // Inner exception type
    // -----------------------------------------------------------------------

    /**
     * Unchecked exception wrapping Kafka send failures so they can be mapped
     * to appropriate HTTP responses by the global exception handler.
     */
    public static class KafkaPublishException extends RuntimeException {
        public KafkaPublishException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
