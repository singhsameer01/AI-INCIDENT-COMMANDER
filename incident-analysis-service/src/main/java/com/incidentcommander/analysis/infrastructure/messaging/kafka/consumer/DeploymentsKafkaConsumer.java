package com.incidentcommander.analysis.infrastructure.messaging.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.common.event.DeploymentEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Kafka consumer for the {@code deployments.events} topic.
 *
 * <p>Stores recent deployments in Redis with a 30-minute TTL so that the
 * {@code DeploymentErrorCorrelationRule} can correlate errors with recent
 * deployments during the same observation window.</p>
 *
 * <p>Redis key format: {@code deployment:{serviceName}:{deploymentId}}</p>
 */
@Component
public class DeploymentsKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeploymentsKafkaConsumer.class);
    private static final Duration DEPLOYMENT_TTL = Duration.ofMinutes(30);
    private static final String KEY_PREFIX = "deployment:";

    private final ObjectMapper objectMapper;
    private final ReactiveStringRedisTemplate redisTemplate;

    public DeploymentsKafkaConsumer(ObjectMapper objectMapper,
                                     ReactiveStringRedisTemplate redisTemplate) {
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplate;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).DEPLOYMENTS_EVENTS}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record, Acknowledgment acknowledgment) {
        try {
            DeploymentEvent event = objectMapper.readValue(record.value(), DeploymentEvent.class);
            storeDeployment(event);
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process deployment record at offset {}: {}",
                    record.offset(), ex.getMessage(), ex);
            acknowledgment.acknowledge();
        }
    }

    private void storeDeployment(DeploymentEvent event) {
        if (event.deploymentId() == null || event.serviceName() == null) {
            return;
        }
        String redisKey = KEY_PREFIX + event.serviceName() + ":" + event.deploymentId();
        String redisValue = event.deploymentId();

        redisTemplate.opsForValue()
                .set(redisKey, redisValue, DEPLOYMENT_TTL)
                .subscribe(
                        result -> log.debug("Stored deployment {} for service {} in Redis (TTL={})",
                                event.deploymentId(), event.serviceName(), DEPLOYMENT_TTL),
                        ex -> log.error("Failed to store deployment {} in Redis: {}",
                                event.deploymentId(), ex.getMessage(), ex)
                );
    }
}
