package com.incidentcommander.ai.infrastructure.ai.config;

import com.incidentcommander.ai.domain.service.ConfidenceCalibrationService;
import com.incidentcommander.ai.domain.service.ContextDocumentBuilder;
import com.incidentcommander.ai.domain.service.PromptInjectionDetector;
import com.incidentcommander.common.security.SecurityConstants;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Spring AI configuration.
 *
 * <p>Most Spring AI beans (ChatModel, EmbeddingModel, VectorStore) are auto-configured
 * by the Spring AI starters via application.yml properties. This class only declares
 * beans that require explicit wiring or customisation.</p>
 */
@Configuration
public class SpringAIConfig {

    /**
     * Primary ChatClient backed by OpenAI's GPT-4o model.
     *
     * <p>Explicitly injects {@link OpenAiChatModel} to avoid ambiguity when both the
     * OpenAI and Anthropic starters are on the classpath. Advisors (PromptInjectionGuardAdvisor,
     * TokenCountingAdvisor, AuditLoggingAdvisor) are added per-call in the orchestrator
     * using {@code chatClient.prompt().advisors(...)}.</p>
     *
     * @param openAiChatModel auto-configured by spring-ai-openai-spring-boot-starter
     */
    @Bean
    @Primary
    public ChatClient chatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel).build();
    }

    /**
     * Anthropic-specific ChatClient, created only when {@link AnthropicChatModel} is present
     * in the Spring context (i.e. when the Anthropic API key is configured and the fallback
     * feature is enabled).
     *
     * <p>Qualifies as "anthropicChatClient" so that {@link
     * com.incidentcommander.ai.infrastructure.ai.model.AnthropicModelAdapter} can inject it
     * without ambiguity.</p>
     */
    @Bean(name = "anthropicChatClient")
    @ConditionalOnBean(AnthropicChatModel.class)
    public ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel) {
        return ChatClient.builder(anthropicChatModel).build();
    }

    // -------------------------------------------------------------------------
    // Pure domain service beans (no Spring annotations on the classes themselves)
    // -------------------------------------------------------------------------

    @Bean
    public PromptInjectionDetector promptInjectionDetector() {
        return new PromptInjectionDetector(SecurityConstants.INJECTION_PATTERNS);
    }

    @Bean
    public ContextDocumentBuilder contextDocumentBuilder() {
        return new ContextDocumentBuilder();
    }

    @Bean
    public ConfidenceCalibrationService confidenceCalibrationService() {
        return new ConfidenceCalibrationService();
    }
}
