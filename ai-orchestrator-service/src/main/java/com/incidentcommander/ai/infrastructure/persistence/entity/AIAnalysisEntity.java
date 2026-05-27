package com.incidentcommander.ai.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA entity for persisting incident analysis results in PostgreSQL.
 * Schema: {@code ai_orchestrator.ai_analyses}.
 */
@Entity
@Table(name = "ai_analyses", schema = "ai_orchestrator")
public class AIAnalysisEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "incident_id", nullable = false, length = 255)
    private String incidentId;

    @Column(name = "analysis_type", nullable = false, length = 50)
    private String analysisType;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "root_cause_summary", columnDefinition = "TEXT")
    private String rootCauseSummary;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "input_tokens")
    private Integer inputTokens;

    @Column(name = "output_tokens")
    private Integer outputTokens;

    @Column(name = "latency_ms")
    private Long latencyMs;

    @Column(name = "model_provider", length = 100)
    private String modelProvider;

    @Column(name = "model_name", length = 100)
    private String modelName;

    @Column(name = "rag_documents_used", columnDefinition = "TEXT")
    private String ragDocumentsUsed;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected AIAnalysisEntity() {}

    // Getters
    public UUID getId() { return id; }
    public String getIncidentId() { return incidentId; }
    public String getAnalysisType() { return analysisType; }
    public String getStatus() { return status; }
    public String getRootCauseSummary() { return rootCauseSummary; }
    public Double getConfidenceScore() { return confidenceScore; }
    public Integer getInputTokens() { return inputTokens; }
    public Integer getOutputTokens() { return outputTokens; }
    public Long getLatencyMs() { return latencyMs; }
    public String getModelProvider() { return modelProvider; }
    public String getModelName() { return modelName; }
    public String getRagDocumentsUsed() { return ragDocumentsUsed; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }

    // Setters
    public void setId(UUID id) { this.id = id; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }
    public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
    public void setStatus(String status) { this.status = status; }
    public void setRootCauseSummary(String rootCauseSummary) { this.rootCauseSummary = rootCauseSummary; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }
    public void setInputTokens(Integer inputTokens) { this.inputTokens = inputTokens; }
    public void setOutputTokens(Integer outputTokens) { this.outputTokens = outputTokens; }
    public void setLatencyMs(Long latencyMs) { this.latencyMs = latencyMs; }
    public void setModelProvider(String modelProvider) { this.modelProvider = modelProvider; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public void setRagDocumentsUsed(String ragDocumentsUsed) { this.ragDocumentsUsed = ragDocumentsUsed; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
