package com.incidentcommander.ai.infrastructure.ai.advisor;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

/**
 * Spring AI advisor that records input and output token usage to Micrometer counters.
 *
 * <p>Runs near the end of the advisor chain ({@code LOWEST_PRECEDENCE - 10}) so it
 * captures the final token counts after all other advisors have modified the prompt.</p>
 */
@Component
public class TokenCountingAdvisor implements CallAroundAdvisor {

    private static final Logger log = LoggerFactory.getLogger(TokenCountingAdvisor.class);

    private static final String COUNTER_INPUT = "ai.tokens.input";
    private static final String COUNTER_OUTPUT = "ai.tokens.output";

    private final MeterRegistry meterRegistry;

    public TokenCountingAdvisor(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Override
    public String getName() {
        return "TokenCountingAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 10;
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        AdvisedResponse response = chain.nextAroundCall(advisedRequest);
        try {
            if (response != null && response.response() != null
                    && response.response().getMetadata() != null
                    && response.response().getMetadata().getUsage() != null) {

                var usage = response.response().getMetadata().getUsage();

                // Spring AI 1.0.0: getPromptTokens() for input, getOutputTokens() for output
                Integer inputTokens = usage.getPromptTokens();
                Integer outputTokens = usage.getOutputTokens();

                if (inputTokens != null) {
                    meterRegistry.counter(COUNTER_INPUT).increment(inputTokens.doubleValue());
                }
                if (outputTokens != null) {
                    meterRegistry.counter(COUNTER_OUTPUT).increment(outputTokens.doubleValue());
                }
            }
        } catch (Exception e) {
            log.debug("Could not record token usage metrics: {}", e.getMessage());
        }
        return response;
    }
}
