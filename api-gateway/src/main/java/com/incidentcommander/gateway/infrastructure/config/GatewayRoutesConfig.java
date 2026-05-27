package com.incidentcommander.gateway.infrastructure.config;

import com.incidentcommander.gateway.infrastructure.filter.CorrelationIdGatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("telemetry-ingestion", r -> r
                .path("/api/v1/telemetry/**")
                .filters(f -> f
                    .rewritePath("/api/v1/telemetry/(?<segment>.*)", "/${segment}")
                    .filter(new CorrelationIdGatewayFilter())
                )
                .uri("lb://telemetry-ingestion-service"))
            .route("incident-analysis", r -> r
                .path("/api/v1/incidents/**")
                .filters(f -> f
                    .rewritePath("/api/v1/incidents/(?<segment>.*)", "/incidents/${segment}")
                )
                .uri("lb://incident-analysis-service"))
            .route("remediation", r -> r
                .path("/api/v1/remediation/**")
                .filters(f -> f
                    .rewritePath("/api/v1/remediation/(?<segment>.*)", "/remediation/${segment}")
                )
                .uri("lb://remediation-service"))
            .route("audit", r -> r
                .path("/api/v1/audit/**")
                .filters(f -> f
                    .rewritePath("/api/v1/audit/(?<segment>.*)", "/audit/${segment}")
                )
                .uri("lb://audit-service"))
            .route("ai", r -> r
                .path("/api/v1/ai/**", "/api/v1/knowledge/**", "/health/ai")
                .filters(f -> f
                    .rewritePath("/api/v1/ai/(?<segment>.*)", "/ai/${segment}")
                )
                .uri("lb://ai-orchestrator-service"))
            .route("notifications", r -> r
                .path("/api/v1/notifications/**")
                .filters(f -> f
                    .rewritePath("/api/v1/notifications/(?<segment>.*)", "/notifications/${segment}")
                )
                .uri("lb://notification-service"))
            .build();
    }
}
