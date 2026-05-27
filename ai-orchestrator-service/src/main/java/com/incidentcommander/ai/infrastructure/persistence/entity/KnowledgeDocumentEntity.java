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
 * JPA entity for knowledge documents stored in PostgreSQL.
 * The vector embedding is stored separately in the pgvector {@code vector_store} table
 * managed by Spring AI — this entity tracks document metadata only.
 *
 * Schema: {@code ai_orchestrator.knowledge_documents}.
 */
@Entity
@Table(name = "knowledge_documents", schema = "ai_orchestrator")
public class KnowledgeDocumentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType;

    @Column(name = "source", length = 500)
    private String source;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * Comma-separated tag list serialised as a JSON array string.
     * Example: {@code ["runbook","database","postgres"]}
     */
    @Column(name = "tags", columnDefinition = "TEXT")
    private String tags;

    /**
     * Service names this document applies to, serialised as a JSON array string.
     * Example: {@code ["order-service","payment-service"]}
     */
    @Column(name = "service_names", columnDefinition = "TEXT")
    private String serviceNames;

    @Column(name = "indexed_at")
    private Instant indexedAt;

    protected KnowledgeDocumentEntity() {}

    // Getters
    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public String getDocumentType() { return documentType; }
    public String getSource() { return source; }
    public String getContent() { return content; }
    public String getTags() { return tags; }
    public String getServiceNames() { return serviceNames; }
    public Instant getIndexedAt() { return indexedAt; }

    // Setters
    public void setId(UUID id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }
    public void setSource(String source) { this.source = source; }
    public void setContent(String content) { this.content = content; }
    public void setTags(String tags) { this.tags = tags; }
    public void setServiceNames(String serviceNames) { this.serviceNames = serviceNames; }
    public void setIndexedAt(Instant indexedAt) { this.indexedAt = indexedAt; }
}
