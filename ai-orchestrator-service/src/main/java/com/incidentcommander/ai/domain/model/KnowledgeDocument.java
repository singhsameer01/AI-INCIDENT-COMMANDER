package com.incidentcommander.ai.domain.model;

import com.incidentcommander.common.enums.DocumentType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Domain model representing a knowledge document (runbook, SOP, architecture doc, etc.)
 * stored in the RAG knowledge base.
 */
public class KnowledgeDocument {

    private String id;
    private String title;
    private DocumentType documentType;
    private String source;
    private String content;
    private List<Double> embedding;
    private List<String> tags;
    private List<String> serviceNames;
    private Instant indexedAt;

    public KnowledgeDocument() {
        this.id = UUID.randomUUID().toString();
        this.indexedAt = Instant.now();
        this.tags = new ArrayList<>();
        this.serviceNames = new ArrayList<>();
        this.embedding = new ArrayList<>();
    }

    public KnowledgeDocument(String title, DocumentType documentType, String source, String content,
                              List<String> tags, List<String> serviceNames) {
        this();
        this.title = title;
        this.documentType = documentType;
        this.source = source;
        this.content = content;
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.serviceNames = serviceNames != null ? new ArrayList<>(serviceNames) : new ArrayList<>();
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public DocumentType getDocumentType() { return documentType; }
    public String getSource() { return source; }
    public String getContent() { return content; }
    public List<Double> getEmbedding() { return List.copyOf(embedding); }
    public List<String> getTags() { return List.copyOf(tags); }
    public List<String> getServiceNames() { return List.copyOf(serviceNames); }
    public Instant getIndexedAt() { return indexedAt; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public void setSource(String source) { this.source = source; }
    public void setContent(String content) { this.content = content; }
    public void setEmbedding(List<Double> embedding) {
        this.embedding = embedding != null ? new ArrayList<>(embedding) : new ArrayList<>();
    }
    public void setTags(List<String> tags) {
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
    }
    public void setServiceNames(List<String> serviceNames) {
        this.serviceNames = serviceNames != null ? new ArrayList<>(serviceNames) : new ArrayList<>();
    }
    public void setIndexedAt(Instant indexedAt) { this.indexedAt = indexedAt; }
}
