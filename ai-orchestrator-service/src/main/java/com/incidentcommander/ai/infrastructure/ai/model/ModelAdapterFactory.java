package com.incidentcommander.ai.infrastructure.ai.model;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

/**
 * Factory that provides the primary and optional fallback {@link ModelAdapter}.
 *
 * <p>The primary adapter is always OpenAI. The Anthropic fallback adapter is optional
 * and only present when {@code ai.model.fallback.enabled=true}.</p>
 */
@Component
public class ModelAdapterFactory {

    private final OpenAIModelAdapter openAIAdapter;
    private final AnthropicModelAdapter anthropicAdapter;

    @Autowired
    public ModelAdapterFactory(
            OpenAIModelAdapter openAIAdapter,
            @Autowired(required = false) AnthropicModelAdapter anthropicAdapter) {
        this.openAIAdapter = openAIAdapter;
        this.anthropicAdapter = anthropicAdapter;
    }

    /**
     * Returns the primary (OpenAI) model adapter.
     */
    public ModelAdapter getPrimary() {
        return openAIAdapter;
    }

    /**
     * Returns the fallback (Anthropic) adapter, or {@code null} if not configured.
     */
    @Nullable
    public ModelAdapter getFallback() {
        return anthropicAdapter;
    }
}
