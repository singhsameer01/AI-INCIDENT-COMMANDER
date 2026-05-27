package com.incidentcommander.gateway.infrastructure.filter;

import com.incidentcommander.common.security.SecurityConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class PromptInjectionDetectionFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(PromptInjectionDetectionFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        // Only scan AI and knowledge endpoints
        String path = request.getPath().value();
        if (!path.contains("/ai/") && !path.contains("/knowledge/")) {
            return chain.filter(exchange);
        }
        // Read body and check for injection patterns
        // For performance, we only scan request URI parameters here (body scanning requires caching)
        String queryString = request.getURI().getQuery();
        if (queryString != null) {
            String lower = queryString.toLowerCase();
            for (String pattern : SecurityConstants.INJECTION_PATTERNS) {
                if (lower.contains(pattern.toLowerCase())) {
                    log.warn("Prompt injection detected in query for path {}: pattern '{}'", path, pattern);
                    exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
                    return exchange.getResponse().setComplete();
                }
            }
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100;
    }
}
