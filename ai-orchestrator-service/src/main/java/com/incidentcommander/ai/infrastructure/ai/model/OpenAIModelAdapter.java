package com.incidentcommander.ai.infrastructure.ai.model;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * ModelAdapter implementation backed by OpenAI (gpt-4o).
 * Uses the auto-configured primary {@link ChatClient} bean.
 */
@Component
public class OpenAIModelAdapter implements ModelAdapter {

    private final ChatClient chatClient;

    public OpenAIModelAdapter(ChatClient chatClient) {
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
        return "gpt-4o";
    }

    @Override
    public String getProvider() {
        return "openai";
    }
}
