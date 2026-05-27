package com.incidentcommander.notification.infrastructure.messaging.kafka.consumer;

import com.incidentcommander.common.event.NotificationEvent;
import com.incidentcommander.notification.infrastructure.service.NotificationDispatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that listens on the {@code notifications.events} topic and
 * delegates each event to the {@link NotificationDispatchService}.
 *
 * <p>The reactive pipeline is fire-and-forget ({@code subscribe()}) because
 * Kafka listener threads must not be blocked. Any errors are handled inside
 * the dispatch pipeline itself.</p>
 */
@Component
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationDispatchService dispatchService;

    public NotificationEventConsumer(NotificationDispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @KafkaListener(
            topics = "#{T(com.incidentcommander.common.kafka.KafkaTopics).NOTIFICATIONS_EVENTS}",
            groupId = "notification-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleNotification(NotificationEvent event) {
        log.debug("Received NotificationEvent: type={}, incidentId={}, channel={}",
                event.notificationType(), event.incidentId(), event.preferredChannel());

        dispatchService.dispatch(event)
                .subscribe(
                        v -> { /* success — logged inside dispatch */ },
                        ex -> log.error("Unhandled error dispatching notification for incident {}: {}",
                                event.incidentId(), ex.getMessage(), ex)
                );
    }
}
