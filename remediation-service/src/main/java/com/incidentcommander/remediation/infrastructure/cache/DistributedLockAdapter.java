package com.incidentcommander.remediation.infrastructure.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class DistributedLockAdapter {

    private static final Logger log = LoggerFactory.getLogger(DistributedLockAdapter.class);
    private static final String LOCK_PREFIX = "lock:";

    private final ReactiveRedisTemplate<String, String> redisTemplate;

    public DistributedLockAdapter(ReactiveRedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Mono<Boolean> tryAcquireLock(String lockKey, Duration ttl) {
        String fullKey = LOCK_PREFIX + lockKey;
        return redisTemplate.opsForValue()
                .setIfAbsent(fullKey, "locked", ttl)
                .doOnNext(acquired -> {
                    if (Boolean.TRUE.equals(acquired)) {
                        log.debug("Lock acquired: {}", fullKey);
                    } else {
                        log.debug("Lock already held: {}", fullKey);
                    }
                })
                .onErrorResume(ex -> {
                    log.warn("Failed to acquire lock {}: {}", fullKey, ex.getMessage());
                    return Mono.just(false);
                });
    }

    public Mono<Void> releaseLock(String lockKey) {
        String fullKey = LOCK_PREFIX + lockKey;
        return redisTemplate.delete(fullKey)
                .doOnNext(deleted -> log.debug("Lock released: {} (deleted={})", fullKey, deleted))
                .onErrorResume(ex -> {
                    log.warn("Failed to release lock {}: {}", fullKey, ex.getMessage());
                    return Mono.just(0L);
                })
                .then();
    }
}
