package com.incidentcommander.audit.domain.model;

import java.beans.ConstructorProperties;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Domain model representing a single immutable audit record.
 * State is set once at construction time. No Spring annotations.
 * <p>
 * {@link ConstructorProperties} is present so that MapStruct 1.6+ can wire
 * this all-args constructor during mapping code generation.
 */
public final class AuditRecord {

    private final String id;
    private final String eventType;
    private final String actorId;
    private final String actorRole;
    private final String action;
    private final String resourceType;
    private final String resourceId;
    private final String incidentId;
    private final String ipAddress;
    private final String userAgent;
    private final String requestId;
    private final String payloadBefore;
    private final String payloadAfter;
    private final Map<String, String> metadata;
    private final Instant occurredAt;
    private final String recordHash;
    private final String prevRecordHash;

    @ConstructorProperties({
            "id", "eventType", "actorId", "actorRole", "action",
            "resourceType", "resourceId", "incidentId",
            "ipAddress", "userAgent", "requestId",
            "payloadBefore", "payloadAfter", "metadata",
            "occurredAt", "recordHash", "prevRecordHash"
    })
    public AuditRecord(
            String id,
            String eventType,
            String actorId,
            String actorRole,
            String action,
            String resourceType,
            String resourceId,
            String incidentId,
            String ipAddress,
            String userAgent,
            String requestId,
            String payloadBefore,
            String payloadAfter,
            Map<String, String> metadata,
            Instant occurredAt,
            String recordHash,
            String prevRecordHash) {
        Objects.requireNonNull(eventType, "eventType must not be null");
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        Objects.requireNonNull(recordHash, "recordHash must not be null");

        this.id = id;
        this.eventType = eventType;
        this.actorId = actorId;
        this.actorRole = actorRole;
        this.action = action;
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        this.incidentId = incidentId;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.requestId = requestId;
        this.payloadBefore = payloadBefore;
        this.payloadAfter = payloadAfter;
        this.metadata = metadata != null ? Collections.unmodifiableMap(metadata) : Collections.emptyMap();
        this.occurredAt = occurredAt;
        this.recordHash = recordHash;
        this.prevRecordHash = prevRecordHash;
    }

    public String getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public String getActorId() {
        return actorId;
    }

    public String getActorRole() {
        return actorRole;
    }

    public String getAction() {
        return action;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getPayloadBefore() {
        return payloadBefore;
    }

    public String getPayloadAfter() {
        return payloadAfter;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getRecordHash() {
        return recordHash;
    }

    public String getPrevRecordHash() {
        return prevRecordHash;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AuditRecord that = (AuditRecord) o;
        return Objects.equals(recordHash, that.recordHash);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordHash);
    }

    @Override
    public String toString() {
        return "AuditRecord{" +
                "id='" + id + '\'' +
                ", eventType='" + eventType + '\'' +
                ", actorId='" + actorId + '\'' +
                ", action='" + action + '\'' +
                ", occurredAt=" + occurredAt +
                ", recordHash='" + recordHash + '\'' +
                '}';
    }
}
