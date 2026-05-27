package com.incidentcommander.notification.infrastructure.channel;

import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.notification.domain.model.NotificationRequest;
import com.incidentcommander.notification.domain.model.SlackMessage;
import com.incidentcommander.notification.domain.model.SlackMessage.SlackAttachment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Sends notifications to Slack via incoming webhooks.
 *
 * <p>P0 incidents are routed to a dedicated high-priority webhook when configured;
 * all other severities use the default webhook. Both are optional — if blank the
 * send is silently skipped.</p>
 */
@Component
public class SlackNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(SlackNotificationChannel.class);

    private final WebClient webClient;
    private final String defaultWebhookUrl;
    private final String p0WebhookUrl;

    public SlackNotificationChannel(
            WebClient.Builder webClientBuilder,
            @Value("${notification.slack.webhook-url:}") String defaultWebhookUrl,
            @Value("${notification.slack.p0-webhook-url:}") String p0WebhookUrl) {
        this.webClient = webClientBuilder.build();
        this.defaultWebhookUrl = defaultWebhookUrl;
        this.p0WebhookUrl = p0WebhookUrl;
    }

    /**
     * Dispatches a Slack notification for the given request.
     *
     * @param request the fully resolved notification request
     * @return a {@link Mono} that completes when the webhook call finishes, or empty on skip/error
     */
    public Mono<Void> send(NotificationRequest request) {
        String webhookUrl = resolveWebhookUrl(request.severity());

        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.debug("Slack webhook URL not configured — skipping notification for incident {}",
                    request.incidentId());
            return Mono.empty();
        }

        SlackMessage message = buildSlackMessage(request);

        return webClient.post()
                .uri(webhookUrl)
                .bodyValue(message)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnSuccess(v -> log.info("Slack notification sent for incident {} ({})",
                        request.incidentId(), request.severity()))
                .onErrorResume(ex -> {
                    log.error("Failed to send Slack notification for incident {}: {}",
                            request.incidentId(), ex.getMessage(), ex);
                    return Mono.empty();
                });
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private String resolveWebhookUrl(IncidentSeverity severity) {
        if (severity == IncidentSeverity.P0 && p0WebhookUrl != null && !p0WebhookUrl.isBlank()) {
            return p0WebhookUrl;
        }
        return defaultWebhookUrl;
    }

    private SlackMessage buildSlackMessage(NotificationRequest request) {
        String color = toSlackColor(request.severity());
        String footer = "AI Incident Commander | " + request.severity().name()
                + " | " + request.type().name();

        SlackAttachment attachment = new SlackAttachment(
                color,
                request.title(),
                request.message(),
                footer
        );

        return new SlackMessage(
                request.title(),
                List.of(attachment)
        );
    }

    private String toSlackColor(IncidentSeverity severity) {
        return switch (severity) {
            case P0 -> "danger";
            case P1 -> "warning";
            default -> "good";
        };
    }
}
