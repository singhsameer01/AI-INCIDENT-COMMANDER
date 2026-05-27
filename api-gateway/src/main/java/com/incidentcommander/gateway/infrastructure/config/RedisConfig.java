package com.incidentcommander.gateway.infrastructure.config;

import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {

    @Bean
    public RedisRateLimiter defaultRateLimiter() {
        // 100 requests/min (replenishRate=100, burstCapacity=200, requestedTokens=1)
        return new RedisRateLimiter(100, 200, 1);
    }

    @Bean
    public RedisRateLimiter aiRateLimiter() {
        // 20 requests/min for AI endpoints
        return new RedisRateLimiter(20, 40, 1);
    }
}
