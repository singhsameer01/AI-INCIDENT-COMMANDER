package com.incidentcommander.analysis.infrastructure.messaging.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.analysis.application.port.in.CreateIncidentUseCase;
import com.incidentcommander.analysis.domain.model.DetectionContext;
import com.incidentcommander.analysis.infrastructure.detection.engine.RuleBasedDetectionEngine;
import com.incidentcommander.common.event.KubernetesEventRecord;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kafka consumer for the {@code kubernetes.events} topic.
 *
 * <p>Detects crash loops (reason = "BackOff") and OOMKilled events
 * (reason = "OOMKilling") by mapping Kubernetes events into a
 * {@link DetectionContext} and running the detection engine.</p>
 */
@Component
public class KubernetesKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(KubernetesKafkaConsumer.class);

    private static final String REASON_BACK_OFF = "BackOff";
    private static final String REASON_OOM_KILLING = "OOMKilling";

    private final ObjectMapper objectMapper;
    private final RuleBasedDetectionEngine detectionEngine;
    private final CreateIncidentUseCase createIncidentUseCase;

    public KubernetesKafkaConsumer(ObjectMapper objectMapper,
                                    RuleBasedDetectionEngine detectionEngine,
                                    CreateIncidentUseCase createIncidentUseCase) {
        this.objectMapper = objectMapper;
        this.detectionEngine = detectionEngine;
        this.createIncidentUseCase = createIncidentUseCase;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).KUBERNETES_EVENTS}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            KubernetesEventRecord k8sEvent = objectMapper.readValue(
                    record.value(), KubernetesEventRecord.class);
            processKubernetesEvent(k8sEvent);
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process kubernetes event record at offset {}: {}",
                    record.offset(), ex.getMessage(), ex);
            acknowledgment.acknowledge();
        }
    }

    private void processKubernetesEvent(KubernetesEventRecord event) {
        if (event.name() == null || event.reason() == null) {
            return;
        }

        Map<String, Double> metrics = new HashMap<>();

        if (REASON_BACK_OFF.equalsIgnoreCase(event.reason())) {
            // Map restart count from event.count for crash loop detection
            int restartCount = event.count() != null ? event.count() : 0;
            metrics.put("restart_count", (double) restartCount);
        } else if (REASON_OOM_KILLING.equalsIgnoreCase(event.reason())) {
            // OOM kill = treat as a high-severity signal via restart count
            metrics.put("restart_count", 4.0); // Exceeds PodCrashLoopRule threshold
        } else {
            // Not a recognised critical event — skip
            return;
        }

        // Use the pod name as service identifier (best effort)
        String serviceName = deriveServiceName(event);
        Instant now = Instant.now();
        Instant windowStart = event.firstTime() != null ? event.firstTime() : now.minusSeconds(120);
        Instant windowEnd = event.lastTime() != null ? event.lastTime() : now;

        DetectionContext context = new DetectionContext(
                serviceName,
                windowStart,
                windowEnd,
                metrics,
                0L,
                1L,
                List.of(),
                null
        );

        detectionEngine.evaluate(context).ifPresent(result ->
                createIncidentUseCase.create(result)
                        .subscribe(
                                incident -> log.info("Incident {} created from k8s event rule {}",
                                        incident.getId(), result.ruleName()),
                                ex -> log.error("Failed to create incident from kubernetes consumer: {}",
                                        ex.getMessage(), ex)
                        )
        );
    }

    /**
     * Derives a service name from the Kubernetes event. Strips the pod-hash suffix
     * if present (e.g. {@code my-service-7b9f4-xyz} → {@code my-service}).
     */
    private String deriveServiceName(KubernetesEventRecord event) {
        String name = event.name();
        // Kubernetes pod names follow the pattern: <deployment>-<replicaset-hash>-<pod-hash>
        // Strip last two hyphen-separated segments if they look like hashes
        String[] parts = name.split("-");
        if (parts.length > 2) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length - 2; i++) {
                if (i > 0) sb.append("-");
                sb.append(parts[i]);
            }
            return sb.toString();
        }
        return name;
    }
}
