package com.incidentcommander.analysis.domain.model;

import com.incidentcommander.common.enums.IncidentSeverity;
import com.incidentcommander.common.enums.IncidentStatus;

import java.time.Instant;
import java.util.*;

public class Incident {

    private UUID id;
    private String title;
    private String description;
    private IncidentSeverity severity;
    private IncidentStatus status;
    private Instant detectedAt;
    private Instant acknowledgedAt;
    private Instant resolvedAt;
    private Instant closedAt;
    private String primaryService;
    private List<String> affectedServices;
    private String detectionRule;
    private String deploymentCorrelationId;
    private String assignedTo;
    private Map<String, String> tags;
    private Instant createdAt;
    private Instant updatedAt;

    // Private constructor — use factory method
    private Incident() {}

    // Factory method
    public static Incident create(String title, IncidentSeverity severity, String primaryService,
                                  List<String> affectedServices, String detectionRule) {
        Incident incident = new Incident();
        incident.id = UUID.randomUUID();
        incident.title = title;
        incident.severity = severity;
        incident.status = IncidentStatus.OPEN;
        incident.primaryService = primaryService;
        incident.affectedServices = new ArrayList<>(affectedServices);
        incident.detectionRule = detectionRule;
        incident.detectedAt = Instant.now();
        incident.createdAt = Instant.now();
        incident.updatedAt = Instant.now();
        incident.tags = new HashMap<>();
        return incident;
    }

    public void acknowledge(String actorId) {
        if (status != IncidentStatus.OPEN) {
            throw new IllegalStateException("Can only acknowledge OPEN incidents");
        }
        this.status = IncidentStatus.INVESTIGATING;
        this.acknowledgedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void resolve(String resolutionNotes, String actorId) {
        this.status = IncidentStatus.RESOLVED;
        this.resolvedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void close() {
        this.status = IncidentStatus.CLOSED;
        this.closedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void mitigate() {
        this.status = IncidentStatus.MITIGATED;
        this.updatedAt = Instant.now();
    }

    // Public getters (no setters — mutate only through domain methods)
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public IncidentSeverity getSeverity() { return severity; }
    public IncidentStatus getStatus() { return status; }
    public Instant getDetectedAt() { return detectedAt; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public Instant getClosedAt() { return closedAt; }
    public String getPrimaryService() { return primaryService; }
    public List<String> getAffectedServices() { return Collections.unmodifiableList(affectedServices); }
    public String getDetectionRule() { return detectionRule; }
    public String getDeploymentCorrelationId() { return deploymentCorrelationId; }
    public String getAssignedTo() { return assignedTo; }
    public Map<String, String> getTags() { return Collections.unmodifiableMap(tags); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    // Package-level setters for reconstruction from persistence only
    void setId(UUID id) { this.id = id; }
    void setDescription(String description) { this.description = description; }
    void setStatus(IncidentStatus status) { this.status = status; }
    void setAcknowledgedAt(Instant acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
    void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }
    void setDeploymentCorrelationId(String id) { this.deploymentCorrelationId = id; }
    void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    void setTags(Map<String, String> tags) { this.tags = tags; }
    void setCreatedAt(Instant t) { this.createdAt = t; }
    void setUpdatedAt(Instant t) { this.updatedAt = t; }
    void setDetectedAt(Instant t) { this.detectedAt = t; }
    void setSeverity(IncidentSeverity severity) { this.severity = severity; }
    void setTitle(String title) { this.title = title; }
    void setPrimaryService(String primaryService) { this.primaryService = primaryService; }
    void setAffectedServices(List<String> affectedServices) { this.affectedServices = affectedServices; }
    void setDetectionRule(String detectionRule) { this.detectionRule = detectionRule; }
}
