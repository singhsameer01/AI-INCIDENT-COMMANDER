package com.incidentcommander.ai.infrastructure.ai.advisor;

import com.incidentcommander.ai.domain.service.PromptInjectionDetector;
import com.incidentcommander.common.exception.SecurityViolationException;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

/**
 * Spring AI advisor that blocks prompt injection attacks before they reach the model.
 *
 * <p>Runs at {@link Ordered#HIGHEST_PRECEDENCE} so it is the first guard in the chain.
 * Any request whose user text matches a blocked pattern results in a
 * {@link SecurityViolationException} — the call never reaches the LLM.</p>
 */
@Component
public class PromptInjectionGuardAdvisor implements CallAroundAdvisor {

    private final PromptInjectionDetector detector;

    public PromptInjectionGuardAdvisor(PromptInjectionDetector detector) {
        this.detector = detector;
    }

    @Override
    public String getName() {
        return "PromptInjectionGuardAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        String userText = advisedRequest.userText();
        if (userText != null && detector.isInjectionAttempt(userText)) {
            throw new SecurityViolationException("Prompt injection attempt detected");
        }
        return chain.nextAroundCall(advisedRequest);
    }
}
