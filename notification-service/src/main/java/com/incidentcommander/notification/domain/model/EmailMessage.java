package com.incidentcommander.notification.domain.model;

/**
 * Represents an outbound email notification.
 *
 * @param to       recipient address
 * @param subject  email subject line
 * @param htmlBody HTML version of the body (primary)
 * @param textBody plain-text fallback body
 */
public record EmailMessage(
        String to,
        String subject,
        String htmlBody,
        String textBody
) {}
