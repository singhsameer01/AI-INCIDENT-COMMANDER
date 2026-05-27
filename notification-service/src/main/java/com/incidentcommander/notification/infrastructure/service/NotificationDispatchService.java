package com.incidentcommander.notification.infrastructure.service;

import com.incidentcommander.common.enums.NotificationType;
import com.incidentcommander.common.event.NotificationEvent;
import com.incidentcommander.notification.domain.model.NotificationRequest;
import com.incidentcommander.notification.domain.service.DeduplicationService;
import com.incidentcommander.notification.infrastructure.channel.EmailNotificationChannel;
import com.incidentcommander.notification.infrastructure.channel.PagerDutyNotificationChannel;
import com.incidentcommander.notification.infrastructure.channel.SlackNotificationChannel;
import com.incidentcommander.notification.infrastructure.channel.WebhookNotificationChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Application-layer service that orchestrates deduplication and channel routing
 * for every inbound {@link NotificationEvent}.
 *
 * <p>Deduplication is backed by Redis: a key is set with a 5-minute TTL on first
 * dispatch. Subsequent events with the same (type, incidentId, channel) tuple are
 * dropped until the key expires.</p>
 */
@Service
public class NotificationDispatchService {

    private static final Logger log = LoggerFactory.getLogger(NotificationDispatchService.class);

    private static final Duration DEDUP_TTL = Duration.ofMinutes(5);

    private final DeduplicationService deduplicationService;
    private final ReactiveRedisTemplate<String, String> redisTemplate;
    private final SlackNotificationChannel slackChannel;
    private final PagerDutyNotificationChannel pagerdutyChannel;
    private final EmailNotificationChannel emailChannel;
    private final WebhookNotificationChannel webhookChannel;

    public NotificationDispatchService(
            DeduplicationService deduplicationService,
            ReactiveRedisTemplate<String, String> redisTemplate,
            SlackNotificationChannel slackChannel,
            PagerDutyNotificationChannel pagerdutyChannel,
            EmailNotificationChannel emailChannel,
            WebhookNotificationChannel webhookChannel) {
        this.deduplicationService = deduplicationService;
        this.redisTemplate = redisTemplate;
        this.slackChannel = slackChannel;
        this.pagerdutyChannel = pagerdutyChannel;
        this.emailChannel = emailChannel;
        this.webhookChannel = webhookChannel;
    }

    /**
     * Dispatches a {@link NotificationEvent} to the appropriate channel after deduplication.
     *
     * @param event the incoming notification event from Kafka
     * @return a {@link Mono} that completes when the dispatch attempt finishes
     */
    public Mono<Void> dispatch(NotificationEvent event) {
        String incidentIdStr = event.incidentId() != null ? event.incidentId().toString() : "unknown";
        String dedupKey = deduplicationService.generateKey(
                event.notificationType(),
                incidentIdStr,
                event.preferredChannel()
        );
        String redisKey = "notif:" + dedupKey;

        return redisTemplate.opsForValue()
                .setIfAbsent(redisKey, "sent", DEDUP_TTL)
                .flatMap(inserted -> {
                    if (Boolean.FALSE.equals(inserted)) {
                        log.debug("Duplicate notification suppressed — key={}", redisKey);
                        return Mono.empty();
                    }
                    NotificationRequest request = toRequest(event, incidentIdStr);
                    return route(event, request)
                            .doOnSuccess(v -> log.info(
                                    "Notification dispatched: type={}, incidentId={}, channel={}",
                                    event.notificationType(), incidentIdStr, event.preferredChannel()))
                            .doOnError(ex -> log.error(
                                    "Notification dispatch error: type={}, incidentId={}: {}",
                                    event.notificationType(), incidentIdStr, ex.getMessage(), ex));
                });
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Mono<Void> route(NotificationEvent event, NotificationRequest request) {
        if (event.preferredChannel() == null) {
            log.warn("No channel set on notification event for incident {}; defaulting to SLACK",
                    request.incidentId());
            return slackChannel.send(request);
        }

        return switch (event.preferredChannel()) {
            case SLACK -> slackChannel.send(request);
            case PAGERDUTY -> {
                boolean isResolution =
                        event.notificationType() == NotificationType.INCIDENT_RESOLVED;
                yield pagerdutyChannel.send(request, isResolution);
            }
            case EMAIL -> emailChannel.send(request);
            case WEBHOOK -> webhookChannel.send(request);
        };
    }

    private NotificationRequest toRequest(NotificationEvent event, String incidentIdStr) {
        return new NotificationRequest(
                UUID.randomUUID().toString(),
                event.notificationType(),
                incidentIdStr,
                event.severity(),
                event.title(),
                event.message(),
                event.recipients(),
                event.preferredChannel(),
                event.metadata(),
                Instant.now()
        );
    }
}
