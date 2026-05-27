package com.incidentcommander.ai.infrastructure.ai.advisor;

import com.incidentcommander.ai.application.port.out.AnalysisEventPublisherPort;
import com.incidentcommander.common.event.AuditEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

/**
 * Spring AI advisor that publishes an audit record for every LLM call.
 *
 * <p>Runs last in the advisor chain ({@link Ordered#LOWEST_PRECEDENCE}) so it
 * captures the fully-processed request and response. The audit event is published
 * asynchronously (non-blocking) via {@code .subscribe()}.</p>
 */
@Component
public class AuditLoggingAdvisor implements CallAroundAdvisor {

    private static final Logger log = LoggerFactory.getLogger(AuditLoggingAdvisor.class);

    private final AnalysisEventPublisherPort publisher;

    public AuditLoggingAdvisor(AnalysisEventPublisherPort publisher) {
        this.publisher = publisher;
    }

    @Override
    public String getName() {
        return "AuditLoggingAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        AdvisedResponse response = chain.nextAroundCall(advisedRequest);

        AuditEvent auditEvent = new AuditEvent(
                "AI_CHAT_CALL",
                "ai-orchestrator-service",
                "SYSTEM",
                "LLM_CALL",
                "ChatRequest",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                Map.of("userTextLength", advisedRequest.userText() != null
                        ? advisedRequest.userText().length() : 0),
                Instant.now()
        );

        publisher.publishAudit(auditEvent)
                .subscribe(
                        null,
                        e -> log.debug("Failed to publish audit event for LLM call: {}", e.getMessage())
                );

        return response;
    }
}
