package com.incidentcommander.ai.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis configuration providing a {@link ReactiveRedisTemplate} with String key/value
 * serialisers. The underlying {@link ReactiveRedisConnectionFactory} (Lettuce) is
 * auto-configured by Spring Boot from {@code spring.data.redis.*} properties.
 */
@Configuration
public class RedisConfig {

    /**
     * Reactive Redis template using {@link StringRedisSerializer} for both keys and values.
     * The connection factory is injected from Spring Boot's auto-configuration.
     *
     * @param connectionFactory auto-configured LettuceConnectionFactory
     */
    @Bean
    public ReactiveRedisTemplate<String, String> reactiveRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory) {

        StringRedisSerializer serializer = new StringRedisSerializer();

        RedisSerializationContext<String, String> context =
                RedisSerializationContext.<String, String>newSerializationContext(serializer)
                        .key(serializer)
                        .value(serializer)
                        .hashKey(serializer)
                        .hashValue(serializer)
                        .build();

        return new ReactiveRedisTemplate<>(connectionFactory, context);
    }
}
