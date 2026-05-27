package com.incidentcommander.notification.infrastructure.channel;

import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.notification.domain.model.NotificationRequest;
import com.incidentcommander.notification.domain.model.PagerDutyEvent;
import com.incidentcommander.notification.domain.model.PagerDutyEvent.PagerDutyPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Sends notifications to PagerDuty via the Events API v2.
 *
 * <p>Only P0 and P1 incidents produce PagerDuty events; lower severities are
 * silently skipped. Resolution events use the {@code resolve} action.</p>
 */
@Component
public class PagerDutyNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(PagerDutyNotificationChannel.class);

    /** PagerDuty Events API v2 public endpoint — no configuration needed. */
    private static final String PAGERDUTY_EVENTS_URL = "https://events.pagerduty.com/v2/enqueue";

    private final WebClient webClient;
    private final String routingKey;

    public PagerDutyNotificationChannel(
            WebClient.Builder webClientBuilder,
            @Value("${notification.pagerduty.routing-key:}") String routingKey) {
        this.webClient = webClientBuilder.build();
        this.routingKey = routingKey;
    }

    /**
     * Dispatches a PagerDuty event.
     *
     * @param request      the fully resolved notification request
     * @param isResolution {@code true} to send a {@code resolve} action, {@code false} for {@code trigger}
     * @return a {@link Mono} that completes when the API call finishes, or empty on skip/error
     */
    public Mono<Void> send(NotificationRequest request, boolean isResolution) {
        if (routingKey == null || routingKey.isBlank()) {
            log.debug("PagerDuty routing key not configured — skipping notification for incident {}",
                    request.incidentId());
            return Mono.empty();
        }

        // Only alert PagerDuty for high-severity incidents
        if (!isHighSeverity(request.severity()) && !isResolution) {
            log.debug("Skipping PagerDuty for {} incident {} (severity {})",
                    request.type(), request.incidentId(), request.severity());
            return Mono.empty();
        }

        PagerDutyEvent event = buildEvent(request, isResolution);

        return webClient.post()
                .uri(PAGERDUTY_EVENTS_URL)
                .bodyValue(event)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnSuccess(v -> log.info("PagerDuty event ({}) sent for incident {} ({})",
                        event.eventAction(), request.incidentId(), request.severity()))
                .onErrorResume(ex -> {
                    log.error("Failed to send PagerDuty event for incident {}: {}",
                            request.incidentId(), ex.getMessage(), ex);
                    return Mono.empty();
                });
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private boolean isHighSeverity(IncidentSeverity severity) {
        return severity == IncidentSeverity.P0 || severity == IncidentSeverity.P1;
    }

    private PagerDutyEvent buildEvent(NotificationRequest request, boolean isResolution) {
        String eventAction = isResolution ? "resolve" : "trigger";
        String pdSeverity = toPagerDutySeverity(request.severity());

        Map<String, String> customDetails = new HashMap<>();
        customDetails.put("notification_type", request.type().name());
        customDetails.put("incident_id", request.incidentId());
        if (request.metadata() != null) {
            request.metadata().forEach((k, v) -> {
                if (v != null) {
                    customDetails.put(k, v.toString());
                }
            });
        }

        PagerDutyPayload payload = new PagerDutyPayload(
                request.message(),
                pdSeverity,
                "ai-incident-commander",
                request.incidentId(),
                customDetails
        );

        return new PagerDutyEvent(routingKey, eventAction, payload);
    }

    private String toPagerDutySeverity(IncidentSeverity severity) {
        return switch (severity) {
            case P0 -> "critical";
            case P1 -> "error";
            case P2 -> "warning";
            case P3 -> "info";
        };
    }
}
