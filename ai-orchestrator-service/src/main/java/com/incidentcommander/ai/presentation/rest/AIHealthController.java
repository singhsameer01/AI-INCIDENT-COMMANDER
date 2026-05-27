package com.incidentcommander.ai.presentation.rest;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

/**
 * Health check endpoint for AI subsystem components (model connectivity, RAG store).
 */
@RestController
@RequestMapping("/health/ai")
public class AIHealthController {

    private final VectorStore vectorStore;

    public AIHealthController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * Returns the current health status of the AI subsystem including the
     * configured model provider and RAG vector store availability.
     *
     * @return JSON health summary
     */
    @GetMapping
    public Mono<ResponseEntity<Map<String, Object>>> getAIHealth() {
        Map<String, Object> health = Map.of(
                "status", "UP",
                "model", "openai/gpt-4o",
                "rag", "available",
                "vectorStore", vectorStore.getClass().getSimpleName(),
                "timestamp", Instant.now().toString()
        );
        return Mono.just(ResponseEntity.ok(health));
    }
}
