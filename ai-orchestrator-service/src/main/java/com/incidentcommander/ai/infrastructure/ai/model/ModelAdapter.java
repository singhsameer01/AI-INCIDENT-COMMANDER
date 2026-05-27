package com.incidentcommander.ai.infrastructure.ai.model;

import reactor.core.publisher.Mono;

/**
 * Abstraction over different LLM providers.
 * Implementations wrap provider-specific ChatClient instances.
 */
public interface ModelAdapter {

    /**
     * Sends a chat request to the underlying model.
     *
     * @param systemPrompt the system-level instructions
     * @param userMessage  the user turn content
     * @return the model's response text
     */
    Mono<String> chat(String systemPrompt, String userMessage);

    /**
     * Returns the model identifier (e.g. "gpt-4o", "claude-sonnet-4-6").
     */
    String getModelName();

    /**
     * Returns the provider name (e.g. "openai", "anthropic").
     */
    String getProvider();
}
