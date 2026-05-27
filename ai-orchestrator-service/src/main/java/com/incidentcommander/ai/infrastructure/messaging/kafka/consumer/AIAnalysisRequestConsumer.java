package com.incidentcommander.ai.infrastructure.messaging.kafka.consumer;

import com.incidentcommander.ai.application.service.AIAnalysisOrchestrator;
import com.incidentcommander.common.event.AIAnalysisRequestEvent;
import com.incidentcommander.common.kafka.KafkaTopics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that triggers AI analysis when a request event arrives on
 * {@code ai.analysis.request}.
 *
 * <p>Errors are handled by the {@code DefaultErrorHandler} configured in
 * {@link com.incidentcommander.ai.infrastructure.config.KafkaConfig}, which retries
 * twice before publishing to the DLQ topic.</p>
 */
@Component
public class AIAnalysisRequestConsumer {

    private static final Logger log = LoggerFactory.getLogger(AIAnalysisRequestConsumer.class);

    private final AIAnalysisOrchestrator orchestrator;

    public AIAnalysisRequestConsumer(AIAnalysisOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @KafkaListener(
            topics = KafkaTopics.AI_ANALYSIS_REQUEST,
            groupId = "ai-orchestrator-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handleAnalysisRequest(
            @Payload AIAnalysisRequestEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Received AI analysis request: requestId={} incidentId={} type={} partition={} offset={}",
                event.requestId(), event.incidentId(), event.analysisType(), partition, offset);

        orchestrator.analyze(
                        event.incidentId().toString(),
                        event.analysisType(),
                        event.priority(),
                        event.contextHints())
                .subscribe(
                        analysis -> log.info("Analysis completed: id={} status={}", analysis.getId(), analysis.getStatus()),
                        error -> log.error("Analysis failed for requestId={}: {}", event.requestId(), error.getMessage(), error)
                );
    }
}
