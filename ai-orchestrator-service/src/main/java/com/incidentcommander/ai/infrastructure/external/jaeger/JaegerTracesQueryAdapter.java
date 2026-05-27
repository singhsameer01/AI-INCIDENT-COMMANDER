package com.incidentcommander.ai.infrastructure.external.jaeger;

import com.incidentcommander.ai.application.port.out.TracesQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Outbound adapter that retrieves distributed traces from Jaeger via its HTTP API.
 */
@Component
public class JaegerTracesQueryAdapter implements TracesQueryPort {

    private static final Logger log = LoggerFactory.getLogger(JaegerTracesQueryAdapter.class);

    private final WebClient webClient;

    public JaegerTracesQueryAdapter(
            WebClient.Builder webClientBuilder,
            @Value("${external.jaeger.url:http://localhost:16686}") String jaegerUrl) {
        this.webClient = webClientBuilder.baseUrl(jaegerUrl).build();
    }

    @Override
    public Mono<String> queryTraces(String serviceName, String traceId,
                                    Instant from, Instant to) {
        if (traceId != null && !traceId.isBlank()) {
            // Look up a specific trace by ID
            return webClient.get()
                    .uri("/api/traces/{traceId}", traceId)
                    .retrieve()
                    .bodyToMono(String.class)
                    .doOnError(e -> log.warn("Jaeger trace lookup failed for traceId={}: {}", traceId, e.getMessage()))
                    .onErrorReturn("[]");
        }

        // Search traces for the service within the time window
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/traces")
                        .queryParam("service", serviceName)
                        .queryParam("start", from.toEpochMilli() * 1000L)   // microseconds
                        .queryParam("end", to.toEpochMilli() * 1000L)
                        .queryParam("limit", 20)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(e -> log.warn("Jaeger query failed for service={}: {}", serviceName, e.getMessage()))
                .onErrorReturn("[]");
    }
}
