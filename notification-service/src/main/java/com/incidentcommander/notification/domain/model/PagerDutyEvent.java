package com.incidentcommander.notification.domain.model;

import java.util.Map;

/**
 * Represents a PagerDuty Events API v2 payload.
 *
 * @param routingKey   service integration key
 * @param eventAction  {@code trigger} or {@code resolve}
 * @param payload      structured event payload
 */
public record PagerDutyEvent(
        String routingKey,
        String eventAction,
        PagerDutyPayload payload
) {

    /**
     * The nested {@code payload} object required by the PagerDuty Events API v2.
     *
     * @param summary       short human-readable description
     * @param severity      PagerDuty severity: critical, error, warning, or info
     * @param source        component/system generating the event
     * @param component     affected component name
     * @param customDetails additional key/value context
     */
    public record PagerDutyPayload(
            String summary,
            String severity,
            String source,
            String component,
            Map<String, String> customDetails
    ) {}
}
