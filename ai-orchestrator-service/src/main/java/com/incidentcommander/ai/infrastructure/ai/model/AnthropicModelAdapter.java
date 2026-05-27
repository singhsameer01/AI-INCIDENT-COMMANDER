package com.incidentcommander.ai.infrastructure.ai.model;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * ModelAdapter implementation backed by Anthropic Claude (claude-sonnet-4-6).
 *
 * <p>Only activated when {@code ai.model.fallback.enabled=true} is set in configuration.
 * Requires a separate {@code anthropicChatClient} bean configured via a dedicated
 * Spring AI Anthropic auto-configuration or manual {@code @Bean} declaration.</p>
 */
@Component
@ConditionalOnProperty(name = "ai.model.fallback.enabled", havingValue = "true")
public class AnthropicModelAdapter implements ModelAdapter {

    private final ChatClient chatClient;

    public AnthropicModelAdapter(@Qualifier("anthropicChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public Mono<String> chat(String systemPrompt, String userMessage) {
        return Mono.fromCallable(() ->
                chatClient.prompt()
                        .system(systemPrompt)
                        .user(userMessage)
                        .call()
                        .content()
        ).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String getModelName() {
        return "claude-sonnet-4-6";
    }

    @Override
    public String getProvider() {
        return "anthropic";
    }
}
