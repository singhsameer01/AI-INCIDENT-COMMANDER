package com.incidentcommander.analysis.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class IncidentEvidence {

    private UUID id;
    private UUID incidentId;
    private String evidenceType;
    private String sourceSystem;
    private Instant collectedAt;
    private Instant timeWindowStart;
    private Instant timeWindowEnd;
    private Map<String, Object> data;
    private String summary;
    private Double relevanceScore;
    private Instant createdAt;

    // Private constructor — use factory method
    private IncidentEvidence() {}

    public static IncidentEvidence create(UUID incidentId, String evidenceType, String sourceSystem,
                                          Instant start, Instant end, Map<String, Object> data) {
        IncidentEvidence evidence = new IncidentEvidence();
        evidence.id = UUID.randomUUID();
        evidence.incidentId = incidentId;
        evidence.evidenceType = evidenceType;
        evidence.sourceSystem = sourceSystem;
        evidence.collectedAt = Instant.now();
        evidence.timeWindowStart = start;
        evidence.timeWindowEnd = end;
        evidence.data = data;
        evidence.createdAt = Instant.now();
        return evidence;
    }

    public UUID getId() { return id; }
    public UUID getIncidentId() { return incidentId; }
    public String getEvidenceType() { return evidenceType; }
    public String getSourceSystem() { return sourceSystem; }
    public Instant getCollectedAt() { return collectedAt; }
    public Instant getTimeWindowStart() { return timeWindowStart; }
    public Instant getTimeWindowEnd() { return timeWindowEnd; }
    public Map<String, Object> getData() { return data; }
    public String getSummary() { return summary; }
    public Double getRelevanceScore() { return relevanceScore; }
    public Instant getCreatedAt() { return createdAt; }

    // Package-level setters for reconstruction from persistence
    void setId(UUID id) { this.id = id; }
    void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }
    void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }
    void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    void setCollectedAt(Instant collectedAt) { this.collectedAt = collectedAt; }
    void setTimeWindowStart(Instant timeWindowStart) { this.timeWindowStart = timeWindowStart; }
    void setTimeWindowEnd(Instant timeWindowEnd) { this.timeWindowEnd = timeWindowEnd; }
    void setData(Map<String, Object> data) { this.data = data; }
    void setSummary(String summary) { this.summary = summary; }
    void setRelevanceScore(Double relevanceScore) { this.relevanceScore = relevanceScore; }
    void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
