package com.incidentcommander.ai.infrastructure.external.kafka;

import com.incidentcommander.ai.application.port.out.KafkaHealthQueryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Outbound adapter for querying Kafka consumer health metrics.
 *
 * <p>A full implementation would use {@code AdminClient} to fetch consumer group offsets
 * and calculate lag. This stub returns placeholder responses to keep the service
 * deployable without a direct Kafka AdminClient dependency in every environment.</p>
 */
@Component
public class KafkaHealthQueryAdapter implements KafkaHealthQueryPort {

    private static final Logger log = LoggerFactory.getLogger(KafkaHealthQueryAdapter.class);

    @Override
    public Mono<String> queryConsumerLag(String consumerGroup) {
        log.debug("Querying consumer lag for group={}", consumerGroup);
        // TODO: wire KafkaAdminClient to fetch real lag figures
        return Mono.just("kafka health unavailable");
    }

    @Override
    public Mono<String> queryDLQSizes() {
        log.debug("Querying DLQ sizes");
        // TODO: wire KafkaAdminClient to list DLQ topics and their end-offsets
        return Mono.just("kafka health unavailable");
    }
}
