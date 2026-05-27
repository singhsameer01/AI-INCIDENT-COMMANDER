package com.incidentcommander.notification;

import com.incidentcommander.common.enums.NotificationChannel;
import com.incidentcommander.common.enums.NotificationType;
import com.incidentcommander.notification.domain.service.DeduplicationService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeduplicationServiceTest {

    private final DeduplicationService service = new DeduplicationService();

    @Test
    void generateKey_producesStableColonDelimitedKey() {
        String key = service.generateKey(
                NotificationType.INCIDENT_DETECTED,
                "abc-123",
                NotificationChannel.SLACK
        );
        assertThat(key).isEqualTo("INCIDENT_DETECTED:abc-123:SLACK");
    }

    @Test
    void generateKey_differentInputsProduceDifferentKeys() {
        String key1 = service.generateKey(
                NotificationType.INCIDENT_DETECTED, "id-1", NotificationChannel.SLACK);
        String key2 = service.generateKey(
                NotificationType.INCIDENT_RESOLVED, "id-1", NotificationChannel.SLACK);

        assertThat(key1).isNotEqualTo(key2);
    }
}
