package com.incidentcommander.ai.infrastructure.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.SlidingWindowType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Resilience4j circuit breaker configuration for external telemetry data sources.
 *
 * <p>Three circuit breakers are defined — one per telemetry backend — sharing
 * the same conservative settings: 50% failure threshold, 10-call sliding window,
 * and a 30 s wait duration before half-open re-attempt.</p>
 */
@Configuration
public class CircuitBreakerConfig {

    private static final int SLIDING_WINDOW_SIZE = 10;
    private static final float FAILURE_RATE_THRESHOLD = 50.0f;
    private static final Duration WAIT_DURATION_IN_OPEN_STATE = Duration.ofSeconds(30);

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        io.github.resilience4j.circuitbreaker.CircuitBreakerConfig sharedConfig =
                io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.custom()
                        .slidingWindowType(SlidingWindowType.COUNT_BASED)
                        .slidingWindowSize(SLIDING_WINDOW_SIZE)
                        .failureRateThreshold(FAILURE_RATE_THRESHOLD)
                        .waitDurationInOpenState(WAIT_DURATION_IN_OPEN_STATE)
                        .permittedNumberOfCallsInHalfOpenState(3)
                        .automaticTransitionFromOpenToHalfOpenEnabled(true)
                        .build();

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(sharedConfig);

        // Pre-register named circuit breakers for telemetry backends
        registry.circuitBreaker("LogsCircuitBreaker", sharedConfig);
        registry.circuitBreaker("MetricsCircuitBreaker", sharedConfig);
        registry.circuitBreaker("TracesCircuitBreaker", sharedConfig);

        return registry;
    }
}
