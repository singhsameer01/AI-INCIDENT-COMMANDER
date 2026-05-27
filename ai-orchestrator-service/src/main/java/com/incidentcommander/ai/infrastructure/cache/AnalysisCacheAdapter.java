package com.incidentcommander.ai.infrastructure.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Redis-backed cache adapter for AI analysis results and tool call responses.
 *
 * <p>Keys follow a namespaced pattern to prevent collisions:</p>
 * <ul>
 *   <li>{@code analysis:{incidentId}} — cached analysis JSON, TTL 600 s</li>
 *   <li>{@code tool:{toolKey}} — cached tool result, TTL 30 s</li>
 * </ul>
 */
@Component
public class AnalysisCacheAdapter {

    private static final Logger log = LoggerFactory.getLogger(AnalysisCacheAdapter.class);

    private static final String ANALYSIS_KEY_PREFIX = "analysis:";
    private static final String TOOL_KEY_PREFIX = "tool:";
    private static final Duration ANALYSIS_TTL = Duration.ofSeconds(600);
    private static final Duration TOOL_TTL = Duration.ofSeconds(30);

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public AnalysisCacheAdapter(ReactiveRedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Retrieves a cached analysis JSON for the given incident ID.
     *
     * @param incidentId the incident identifier used as part of the cache key
     * @return cached JSON string, or empty if not found
     */
    public Mono<String> getAnalysis(String incidentId) {
        return redisTemplate.opsForValue()
                .get(ANALYSIS_KEY_PREFIX + incidentId)
                .doOnError(e -> log.debug("Redis GET failed for key=analysis:{}: {}", incidentId, e.getMessage()))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Caches an analysis JSON for the given incident ID with a 600 s TTL.
     */
    public Mono<Void> cacheAnalysis(String incidentId, String json) {
        return redisTemplate.opsForValue()
                .set(ANALYSIS_KEY_PREFIX + incidentId, json, ANALYSIS_TTL)
                .doOnError(e -> log.debug("Redis SET failed for key=analysis:{}: {}", incidentId, e.getMessage()))
                .onErrorResume(e -> Mono.just(Boolean.FALSE))
                .then();
    }

    /**
     * Retrieves a cached tool result for the given tool key.
     *
     * @param toolKey composite key identifying the tool + parameters
     * @return cached result string, or empty if not found
     */
    public Mono<String> getToolResult(String toolKey) {
        return redisTemplate.opsForValue()
                .get(TOOL_KEY_PREFIX + toolKey)
                .doOnError(e -> log.debug("Redis GET failed for key=tool:{}: {}", toolKey, e.getMessage()))
                .onErrorResume(e -> Mono.empty());
    }

    /**
     * Caches a tool result with a short 30 s TTL (tool data is volatile).
     */
    public Mono<Void> cacheToolResult(String toolKey, String json) {
        return redisTemplate.opsForValue()
                .set(TOOL_KEY_PREFIX + toolKey, json, TOOL_TTL)
                .doOnError(e -> log.debug("Redis SET failed for key=tool:{}: {}", toolKey, e.getMessage()))
                .onErrorResume(e -> Mono.just(Boolean.FALSE))
                .then();
    }
}
