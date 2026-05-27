package com.incidentcommander.notification.domain.model;

import java.util.List;

/**
 * Represents a Slack incoming-webhook payload.
 *
 * @param text        fallback plain-text body
 * @param attachments list of rich attachments (one per incident summary)
 */
public record SlackMessage(
        String text,
        List<SlackAttachment> attachments
) {

    /**
     * A single Slack message attachment.
     *
     * @param color  sidebar colour: {@code danger}, {@code warning}, or {@code good}
     * @param title  bold attachment heading
     * @param text   attachment body text
     * @param footer small footer annotation
     */
    public record SlackAttachment(
            String color,
            String title,
            String text,
            String footer
    ) {}
}
