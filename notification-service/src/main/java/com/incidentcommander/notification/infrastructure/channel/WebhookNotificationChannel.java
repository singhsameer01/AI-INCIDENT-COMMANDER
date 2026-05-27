package com.incidentcommander.notification.infrastructure.channel;

import com.incidentcommander.notification.domain.model.NotificationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Sends notifications to a generic HTTP webhook endpoint.
 *
 * <p>The full {@link NotificationRequest} is serialised as JSON and POSTed
 * to the configured URL. If the URL is blank the operation is silently skipped.</p>
 */
@Component
public class WebhookNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(WebhookNotificationChannel.class);

    private final WebClient webClient;
    private final String webhookUrl;

    public WebhookNotificationChannel(
            WebClient.Builder webClientBuilder,
            @Value("${notification.webhook.url:}") String webhookUrl) {
        this.webClient = webClientBuilder.build();
        this.webhookUrl = webhookUrl;
    }

    /**
     * POSTs the notification request as JSON to the configured webhook URL.
     *
     * @param request the fully resolved notification request
     * @return a {@link Mono} that completes when the call finishes, or empty on skip/error
     */
    public Mono<Void> send(NotificationRequest request) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.debug("Webhook URL not configured — skipping notification for incident {}",
                    request.incidentId());
            return Mono.empty();
        }

        return webClient.post()
                .uri(webhookUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnSuccess(v -> log.info("Webhook notification sent for incident {}",
                        request.incidentId()))
                .onErrorResume(ex -> {
                    log.error("Failed to send webhook notification for incident {}: {}",
                            request.incidentId(), ex.getMessage(), ex);
                    return Mono.empty();
                });
    }
}
