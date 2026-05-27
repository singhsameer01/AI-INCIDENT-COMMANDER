package com.incidentcommander.notification.infrastructure.filter;

import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@Order(-100)
public class MdcContextFilter implements WebFilter {

    private static final String HEADER_CORRELATION_ID = "X-Correlation-ID";
    private static final String HEADER_USER_ID = "X-User-ID";
    private static final String MDC_CORRELATION_ID = "correlationId";
    private static final String MDC_USER_ID = "userId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = exchange.getRequest().getHeaders()
                .getFirst(HEADER_CORRELATION_ID);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        String userId = exchange.getRequest().getHeaders().getFirst(HEADER_USER_ID);

        exchange.getResponse().getHeaders().add(HEADER_CORRELATION_ID, correlationId);

        final String finalCorrelationId = correlationId;
        final String finalUserId = userId != null ? userId : "anonymous";

        return chain.filter(exchange)
                .contextWrite(ctx -> ctx
                        .put(MDC_CORRELATION_ID, finalCorrelationId)
                        .put(MDC_USER_ID, finalUserId));
    }
}
