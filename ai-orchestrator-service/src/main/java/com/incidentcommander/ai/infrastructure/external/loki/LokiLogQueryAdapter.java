package com.incidentcommander.ai.infrastructure.external.loki;

import com.incidentcommander.ai.application.port.out.LogQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Outbound adapter that queries Grafana Loki for application logs.
 * Uses the Loki query_range HTTP API.
 */
@Component
public class LokiLogQueryAdapter implements LogQueryPort {

    private static final Logger log = LoggerFactory.getLogger(LokiLogQueryAdapter.class);

    private final WebClient webClient;

    public LokiLogQueryAdapter(
            WebClient.Builder webClientBuilder,
            @Value("${external.loki.url:http://localhost:3100}") String lokiUrl) {
        this.webClient = webClientBuilder.baseUrl(lokiUrl).build();
    }

    @Override
    public Mono<String> queryLogs(String serviceName, Instant from, Instant to,
                                  String severity, int limit) {
        // LogQL query: filter by service name and log level
        String query = String.format("{service=\"%s\"} |= \"%s\"", serviceName, severity);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/loki/api/v1/query_range")
                        .queryParam("query", query)
                        .queryParam("start", from.toEpochMilli() + "000000")  // nanoseconds
                        .queryParam("end", to.toEpochMilli() + "000000")
                        .queryParam("limit", limit)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(e -> log.warn("Loki query failed for service={}: {}", serviceName, e.getMessage()))
                .onErrorReturn("[]");
    }
}
