package com.incidentcommander.ai.domain.model;

import com.incidentcommander.common.enums.AnalysisType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Core domain model representing an AI-driven incident analysis.
 * Mutable to allow lifecycle state transitions: PENDING -> PROCESSING -> COMPLETED/FAILED.
 */
public class IncidentAnalysis {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";

    private String id;
    private String incidentId;
    private AnalysisType analysisType;
    private String status;
    private RootCauseAnalysis rootCauseAnalysis;
    private RemediationRecommendations recommendations;
    private int inputTokens;
    private int outputTokens;
    private long latencyMs;
    private Instant createdAt;
    private Instant completedAt;
    private String modelProvider;
    private String modelName;
    private List<String> ragDocumentsUsed;
    private String errorMessage;

    public IncidentAnalysis() {
        this.id = UUID.randomUUID().toString();
        this.status = STATUS_PENDING;
        this.createdAt = Instant.now();
        this.ragDocumentsUsed = new ArrayList<>();
    }

    public IncidentAnalysis(String incidentId, AnalysisType analysisType) {
        this();
        this.incidentId = incidentId;
        this.analysisType = analysisType;
    }

    /**
     * Transitions the analysis to COMPLETED state with all result data.
     */
    public void complete(
            RootCauseAnalysis rca,
            RemediationRecommendations recs,
            int inputTokens,
            int outputTokens,
            long latencyMs,
            String modelProvider,
            String modelName,
            List<String> ragDocumentsUsed) {

        this.rootCauseAnalysis = rca;
        this.recommendations = recs;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.latencyMs = latencyMs;
        this.modelProvider = modelProvider;
        this.modelName = modelName;
        this.ragDocumentsUsed = ragDocumentsUsed != null ? new ArrayList<>(ragDocumentsUsed) : new ArrayList<>();
        this.status = STATUS_COMPLETED;
        this.completedAt = Instant.now();
    }

    /**
     * Transitions the analysis to FAILED state with an error message.
     */
    public void fail(String errorMessage) {
        this.errorMessage = errorMessage;
        this.status = STATUS_FAILED;
        this.completedAt = Instant.now();
    }

    // Getters
    public String getId() { return id; }
    public String getIncidentId() { return incidentId; }
    public AnalysisType getAnalysisType() { return analysisType; }
    public String getStatus() { return status; }
    public RootCauseAnalysis getRootCauseAnalysis() { return rootCauseAnalysis; }
    public RemediationRecommendations getRecommendations() { return recommendations; }
    public int getInputTokens() { return inputTokens; }
    public int getOutputTokens() { return outputTokens; }
    public long getLatencyMs() { return latencyMs; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCompletedAt() { return completedAt; }
    public String getModelProvider() { return modelProvider; }
    public String getModelName() { return modelName; }
    public List<String> getRagDocumentsUsed() { return List.copyOf(ragDocumentsUsed); }
    public String getErrorMessage() { return errorMessage; }

    // Setters (for mapper and reconstruction from persistence)
    public void setId(String id) { this.id = id; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }
    public void setAnalysisType(AnalysisType analysisType) { this.analysisType = analysisType; }
    public void setStatus(String status) { this.status = status; }
    public void setRootCauseAnalysis(RootCauseAnalysis rootCauseAnalysis) { this.rootCauseAnalysis = rootCauseAnalysis; }
    public void setRecommendations(RemediationRecommendations recommendations) { this.recommendations = recommendations; }
    public void setInputTokens(int inputTokens) { this.inputTokens = inputTokens; }
    public void setOutputTokens(int outputTokens) { this.outputTokens = outputTokens; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public void setModelProvider(String modelProvider) { this.modelProvider = modelProvider; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public void setRagDocumentsUsed(List<String> ragDocumentsUsed) {
        this.ragDocumentsUsed = ragDocumentsUsed != null ? new ArrayList<>(ragDocumentsUsed) : new ArrayList<>();
    }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
