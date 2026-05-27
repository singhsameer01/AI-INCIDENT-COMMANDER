package com.incidentcommander.analysis.infrastructure.health;

import org.apache.kafka.clients.admin.AdminClient;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.ReactiveHealthIndicator;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.TimeUnit;

@Component("kafkaHealth")
public class KafkaHealthIndicator implements ReactiveHealthIndicator {

    private final KafkaAdmin kafkaAdmin;

    public KafkaHealthIndicator(KafkaAdmin kafkaAdmin) {
        this.kafkaAdmin = kafkaAdmin;
    }

    @Override
    public Mono<Health> health() {
        return Mono.fromCallable(() -> {
            try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
                client.listTopics().names().get(3, TimeUnit.SECONDS);
                return Health.up().withDetail("kafka", "reachable").build();
            } catch (Exception e) {
                return Health.down().withDetail("kafka", "unreachable").withException(e).build();
            }
        }).subscribeOn(Schedulers.boundedElastic())
          .onErrorReturn(Health.down().withDetail("kafka", "check failed").build());
    }
}
