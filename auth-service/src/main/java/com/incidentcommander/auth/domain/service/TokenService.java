package com.incidentcommander.auth.domain.service;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Service responsible for JWT blacklist management backed by Redis.
 *
 * <p>Keys follow the pattern {@code jwt:blacklist:{jti}}. A blacklisted token
 * entry is stored with a TTL matching (or less than) the token's own expiry so
 * the Redis keyspace does not grow unboundedly.
 */
@Service
public class TokenService {

    private static final String BLACKLIST_KEY_PREFIX = "jwt:blacklist:";

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public TokenService(ReactiveRedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Returns {@code true} if the token identified by {@code jti} has been blacklisted.
     *
     * @param jti the JWT ID claim value
     */
    public Mono<Boolean> isBlacklisted(String jti) {
        String key = BLACKLIST_KEY_PREFIX + jti;
        return redisTemplate.hasKey(key);
    }

    /**
     * Adds the token identified by {@code jti} to the blacklist with the given TTL.
     *
     * <p>The value stored is {@code "revoked"}; only the key presence matters for
     * the blacklist check.
     *
     * @param jti the JWT ID claim value
     * @param ttl how long the entry should live in Redis (should not exceed the token's
     *            remaining validity period)
     */
    public Mono<Boolean> blacklist(String jti, Duration ttl) {
        String key = BLACKLIST_KEY_PREFIX + jti;
        return redisTemplate.opsForValue().set(key, "revoked", ttl);
    }
}
