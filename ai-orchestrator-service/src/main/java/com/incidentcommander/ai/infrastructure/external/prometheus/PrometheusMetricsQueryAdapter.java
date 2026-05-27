package com.incidentcommander.ai.infrastructure.external.prometheus;

import com.incidentcommander.ai.application.port.out.MetricsQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Outbound adapter that queries Prometheus metrics via the query_range HTTP API.
 */
@Component
public class PrometheusMetricsQueryAdapter implements MetricsQueryPort {

    private static final Logger log = LoggerFactory.getLogger(PrometheusMetricsQueryAdapter.class);

    private final WebClient webClient;

    public PrometheusMetricsQueryAdapter(
            WebClient.Builder webClientBuilder,
            @Value("${external.prometheus.url:http://localhost:9090}") String prometheusUrl) {
        this.webClient = webClientBuilder.baseUrl(prometheusUrl).build();
    }

    @Override
    public Mono<String> queryMetrics(String serviceName, String metricName,
                                     Instant from, Instant to) {
        // PromQL: query the metric for the given service
        String promql = String.format("%s{service=\"%s\"}", metricName, serviceName);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/v1/query_range")
                        .queryParam("query", promql)
                        .queryParam("start", from.getEpochSecond())
                        .queryParam("end", to.getEpochSecond())
                        .queryParam("step", "60")
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .doOnError(e -> log.warn("Prometheus query failed for service={}: {}", serviceName, e.getMessage()))
                .onErrorReturn("{}");
    }
}
