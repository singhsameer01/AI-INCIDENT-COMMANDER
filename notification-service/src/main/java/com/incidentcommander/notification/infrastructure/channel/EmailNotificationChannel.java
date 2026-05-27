package com.incidentcommander.notification.infrastructure.channel;

import com.incidentcommander.notification.domain.model.EmailMessage;
import com.incidentcommander.notification.domain.model.NotificationRequest;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Sends notifications via email using JavaMail.
 *
 * <p>The blocking {@link JavaMailSender#send} call is wrapped in
 * {@link Mono#fromRunnable} and subscribed on a bounded-elastic scheduler
 * so it does not block the reactive event loop.</p>
 *
 * <p>TODO: integrate Thymeleaf template rendering for rich HTML emails.
 * Use {@code TemplateEngine.process("incident_detected", context)} to produce
 * the HTML body instead of the inline fallback below.</p>
 */
@Component
public class EmailNotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationChannel.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailNotificationChannel(
            JavaMailSender mailSender,
            @Value("${notification.email.from:noreply@incidentcommander.com}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    /**
     * Sends an email to every recipient in the notification request.
     *
     * @param request the fully resolved notification request
     * @return a {@link Mono} that completes after all mails are enqueued, or empty on error
     */
    public Mono<Void> send(NotificationRequest request) {
        if (request.recipients() == null || request.recipients().isEmpty()) {
            log.debug("No recipients for email notification, incident {}", request.incidentId());
            return Mono.empty();
        }

        return Mono.fromRunnable(() -> {
            for (String recipient : request.recipients()) {
                EmailMessage email = buildEmail(request, recipient);
                sendSingleEmail(email);
            }
        })
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(v -> log.info("Email notification sent for incident {} to {} recipient(s)",
                request.incidentId(), request.recipients().size()))
        .onErrorResume(ex -> {
            log.error("Failed to send email notification for incident {}: {}",
                    request.incidentId(), ex.getMessage(), ex);
            return Mono.empty();
        })
        .then();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private EmailMessage buildEmail(NotificationRequest request, String recipient) {
        String subject = "[" + request.severity().name() + "] " + request.title();

        // Inline HTML body — replace with Thymeleaf rendering when templates are wired in
        String htmlBody = """
                <!DOCTYPE html>
                <html>
                <body>
                  <h2>%s</h2>
                  <p><strong>Incident ID:</strong> %s</p>
                  <p><strong>Severity:</strong> %s</p>
                  <p><strong>Type:</strong> %s</p>
                  <hr/>
                  <p>%s</p>
                </body>
                </html>
                """.formatted(
                escapeHtml(request.title()),
                escapeHtml(request.incidentId()),
                request.severity().name(),
                request.type().name(),
                escapeHtml(request.message())
        );

        String textBody = request.title() + "\n\n"
                + "Incident ID: " + request.incidentId() + "\n"
                + "Severity: " + request.severity().name() + "\n"
                + "Type: " + request.type().name() + "\n\n"
                + request.message();

        return new EmailMessage(recipient, subject, htmlBody, textBody);
    }

    private void sendSingleEmail(EmailMessage email) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(email.to());
            helper.setSubject(email.subject());
            helper.setText(email.textBody(), email.htmlBody());
            mailSender.send(mime);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to build/send MIME message to " + email.to(), ex);
        }
    }

    /** Minimal HTML escaping to prevent XSS in inline-built emails. */
    private String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
