package com.incidentcommander.ai.infrastructure.ai.tools;

import com.incidentcommander.ai.application.port.out.DeploymentQueryPort;
import com.incidentcommander.ai.application.port.out.K8sEventsQueryPort;
import com.incidentcommander.ai.application.port.out.KafkaHealthQueryPort;
import com.incidentcommander.ai.application.port.out.KnowledgeDocumentRepositoryPort;
import com.incidentcommander.ai.application.port.out.LogQueryPort;
import com.incidentcommander.ai.application.port.out.MetricsQueryPort;
import com.incidentcommander.ai.application.port.out.TracesQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Spring AI tool registry.
 *
 * <p>Each {@code @Tool}-annotated method is callable by the LLM during reasoning.
 * This class is passed to the ChatClient via
 * {@code chatClient.prompt().tools(toolRegistry).call()}.</p>
 *
 * <p>All methods are synchronous (blocking with short timeouts) because Spring AI
 * tool calls execute on a virtual thread in Java 21.</p>
 */
@Component
public class ToolRegistry {

    private static final Logger log = LoggerFactory.getLogger(ToolRegistry.class);
    private static final Duration TOOL_TIMEOUT = Duration.ofSeconds(3);

    private final LogQueryPort logQueryPort;
    private final MetricsQueryPort metricsQueryPort;
    private final TracesQueryPort tracesQueryPort;
    private final KafkaHealthQueryPort kafkaHealthQueryPort;
    private final K8sEventsQueryPort k8sEventsQueryPort;
    private final DeploymentQueryPort deploymentQueryPort;
    private final KnowledgeDocumentRepositoryPort knowledgeDocumentRepository;

    public ToolRegistry(
            LogQueryPort logQueryPort,
            MetricsQueryPort metricsQueryPort,
            TracesQueryPort tracesQueryPort,
            KafkaHealthQueryPort kafkaHealthQueryPort,
            K8sEventsQueryPort k8sEventsQueryPort,
            DeploymentQueryPort deploymentQueryPort,
            KnowledgeDocumentRepositoryPort knowledgeDocumentRepository) {

        this.logQueryPort = logQueryPort;
        this.metricsQueryPort = metricsQueryPort;
        this.tracesQueryPort = tracesQueryPort;
        this.kafkaHealthQueryPort = kafkaHealthQueryPort;
        this.k8sEventsQueryPort = k8sEventsQueryPort;
        this.deploymentQueryPort = deploymentQueryPort;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
    }

    @Tool(description = "Query application logs for a service within a time window. "
            + "Parameters: serviceName, fromIso (ISO-8601 instant), toIso (ISO-8601 instant), severity (ERROR/WARN/INFO).")
    public String queryLogs(String serviceName, String fromIso, String toIso, String severity) {
        try {
            return logQueryPort
                    .queryLogs(serviceName, Instant.parse(fromIso), Instant.parse(toIso), severity, 100)
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Log query unavailable")
                    .block();
        } catch (Exception e) {
            log.warn("queryLogs tool error: {}", e.getMessage());
            return "Log query unavailable";
        }
    }

    @Tool(description = "Query Prometheus metrics for a service. "
            + "Parameters: serviceName, metricName (e.g. http_requests_total), fromIso, toIso.")
    public String queryMetrics(String serviceName, String metricName, String fromIso, String toIso) {
        try {
            return metricsQueryPort
                    .queryMetrics(serviceName, metricName, Instant.parse(fromIso), Instant.parse(toIso))
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Metrics query unavailable")
                    .block();
        } catch (Exception e) {
            log.warn("queryMetrics tool error: {}", e.getMessage());
            return "Metrics query unavailable";
        }
    }

    @Tool(description = "Query distributed traces from Jaeger for a service. "
            + "Parameters: serviceName, traceId (optional, may be empty), fromIso, toIso.")
    public String queryTraces(String serviceName, String traceId, String fromIso, String toIso) {
        try {
            String resolvedTraceId = (traceId != null && !traceId.isBlank()) ? traceId : null;
            return tracesQueryPort
                    .queryTraces(serviceName, resolvedTraceId, Instant.parse(fromIso), Instant.parse(toIso))
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Traces query unavailable")
                    .block();
        } catch (Exception e) {
            log.warn("queryTraces tool error: {}", e.getMessage());
            return "Traces query unavailable";
        }
    }

    @Tool(description = "Query Kafka consumer lag and DLQ sizes to assess Kafka health. "
            + "Parameters: consumerGroup (e.g. ai-orchestrator-group).")
    public String queryKafkaHealth(String consumerGroup) {
        try {
            String lag = kafkaHealthQueryPort
                    .queryConsumerLag(consumerGroup)
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Consumer lag unavailable")
                    .block();
            String dlq = kafkaHealthQueryPort
                    .queryDLQSizes()
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("DLQ sizes unavailable")
                    .block();
            return "ConsumerLag: " + lag + " | DLQSizes: " + dlq;
        } catch (Exception e) {
            log.warn("queryKafkaHealth tool error: {}", e.getMessage());
            return "Kafka health unavailable";
        }
    }

    @Tool(description = "Query Kubernetes events for a namespace and service. "
            + "Parameters: namespace (e.g. default), serviceName, fromIso, toIso.")
    public String queryKubernetesEvents(String namespace, String serviceName, String fromIso, String toIso) {
        try {
            return k8sEventsQueryPort
                    .queryEvents(namespace, serviceName, Instant.parse(fromIso), Instant.parse(toIso))
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Kubernetes events unavailable")
                    .block();
        } catch (Exception e) {
            log.warn("queryKubernetesEvents tool error: {}", e.getMessage());
            return "Kubernetes events unavailable";
        }
    }

    @Tool(description = "Fetch recent deployment history for a service to correlate with incidents. "
            + "Parameters: serviceName, fromIso, toIso.")
    public String fetchRecentDeployments(String serviceName, String fromIso, String toIso) {
        try {
            return deploymentQueryPort
                    .queryRecentDeployments(serviceName, Instant.parse(fromIso), Instant.parse(toIso))
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Deployment history unavailable")
                    .block();
        } catch (Exception e) {
            log.warn("fetchRecentDeployments tool error: {}", e.getMessage());
            return "Deployment history unavailable";
        }
    }

    @Tool(description = "Search the incident knowledge base for relevant runbooks, SOPs, and past incident reports. "
            + "Parameters: query (natural language search query).")
    public String searchKnowledgeBase(String query) {
        try {
            return knowledgeDocumentRepository
                    .findSimilar(query, 5)
                    .map(doc -> "[" + doc.getDocumentType() + "] " + doc.getTitle()
                            + " (source: " + doc.getSource() + ")\n" + doc.getContent())
                    .collectList()
                    .map(docs -> docs.isEmpty() ? "No relevant documents found"
                            : String.join("\n---\n", docs))
                    .timeout(TOOL_TIMEOUT)
                    .onErrorReturn("Knowledge base search unavailable")
                    .block();
        } catch (Exception e) {
            log.warn("searchKnowledgeBase tool error: {}", e.getMessage());
            return "Knowledge base search unavailable";
        }
    }
}
