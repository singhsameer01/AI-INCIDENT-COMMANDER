package com.incidentcommander.ai.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.incidentcommander.ai.application.port.out.KnowledgeDocumentRepositoryPort;
import com.incidentcommander.ai.domain.model.KnowledgeDocument;
import com.incidentcommander.ai.infrastructure.persistence.entity.KnowledgeDocumentEntity;
import com.incidentcommander.ai.infrastructure.persistence.repository.KnowledgeDocumentJpaRepository;
import com.incidentcommander.common.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;

/**
 * Hexagonal adapter: bridges the reactive {@link KnowledgeDocumentRepositoryPort}
 * to both JPA (metadata) and the Spring AI VectorStore (embeddings + similarity search).
 */
@Component
public class KnowledgeDocumentRepositoryAdapter implements KnowledgeDocumentRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeDocumentRepositoryAdapter.class);

    private final KnowledgeDocumentJpaRepository jpaRepository;
    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;

    public KnowledgeDocumentRepositoryAdapter(
            KnowledgeDocumentJpaRepository jpaRepository,
            VectorStore vectorStore) {
        this.jpaRepository = jpaRepository;
        this.vectorStore = vectorStore;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Mono<KnowledgeDocument> save(KnowledgeDocument doc) {
        return Mono.fromCallable(() -> {
            // 1. Persist metadata in JPA
            KnowledgeDocumentEntity entity = toEntity(doc);
            KnowledgeDocumentEntity saved = jpaRepository.save(entity);

            // 2. Store in vector store for similarity search
            Document vectorDoc = new Document(
                    saved.getId().toString(),
                    doc.getContent(),
                    Map.of(
                            "title", doc.getTitle(),
                            "documentType", doc.getDocumentType().name(),
                            "source", doc.getSource() != null ? doc.getSource() : "",
                            "tags", String.join(",", doc.getTags()),
                            "serviceNames", String.join(",", doc.getServiceNames())
                    )
            );
            vectorStore.add(List.of(vectorDoc));

            return toDomain(saved, doc.getContent());
        }).subscribeOn(Schedulers.boundedElastic())
                .doOnError(e -> log.error("Failed to save knowledge document title={}: {}", doc.getTitle(), e.getMessage()));
    }

    @Override
    public Flux<KnowledgeDocument> findSimilar(String query, int topK) {
        return Mono.fromCallable(() ->
                // Spring AI 1.0.0: SearchRequest.builder() is the preferred API
                // Fallback: SearchRequest.query(query).withTopK(topK) also works
                vectorStore.similaritySearch(
                        SearchRequest.builder().query(query).topK(topK).build())
        ).subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(this::vectorDocToKnowledgeDocument)
                .doOnError(e -> log.error("Vector search failed for query='{}': {}", query, e.getMessage()));
    }

    // -------------------------------------------------------------------------
    // Mapping helpers
    // -------------------------------------------------------------------------

    private KnowledgeDocumentEntity toEntity(KnowledgeDocument doc) {
        KnowledgeDocumentEntity entity = new KnowledgeDocumentEntity();
        entity.setTitle(doc.getTitle());
        entity.setDocumentType(doc.getDocumentType() != null ? doc.getDocumentType().name() : null);
        entity.setSource(doc.getSource());
        entity.setContent(doc.getContent());
        entity.setIndexedAt(doc.getIndexedAt());
        entity.setTags(toJsonArray(doc.getTags()));
        entity.setServiceNames(toJsonArray(doc.getServiceNames()));
        return entity;
    }

    private KnowledgeDocument toDomain(KnowledgeDocumentEntity entity, String content) {
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setId(entity.getId() != null ? entity.getId().toString() : null);
        doc.setTitle(entity.getTitle());
        doc.setSource(entity.getSource());
        doc.setContent(content);
        doc.setIndexedAt(entity.getIndexedAt());

        if (entity.getDocumentType() != null) {
            try {
                doc.setDocumentType(DocumentType.valueOf(entity.getDocumentType()));
            } catch (IllegalArgumentException e) {
                doc.setDocumentType(DocumentType.INCIDENT_REPORT);
            }
        }

        doc.setTags(fromJsonArray(entity.getTags()));
        doc.setServiceNames(fromJsonArray(entity.getServiceNames()));
        return doc;
    }

    private KnowledgeDocument vectorDocToKnowledgeDocument(Document vectorDoc) {
        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setId(vectorDoc.getId());
        // Spring AI 1.0.0: Document.getText() returns the document content
        doc.setContent(vectorDoc.getText());

        Map<String, Object> meta = vectorDoc.getMetadata();
        if (meta != null) {
            doc.setTitle(meta.getOrDefault("title", "").toString());
            doc.setSource(meta.getOrDefault("source", "").toString());

            String typeStr = meta.getOrDefault("documentType", "").toString();
            if (!typeStr.isBlank()) {
                try {
                    doc.setDocumentType(DocumentType.valueOf(typeStr));
                } catch (IllegalArgumentException e) {
                    doc.setDocumentType(DocumentType.INCIDENT_REPORT);
                }
            }

            String tagsStr = meta.getOrDefault("tags", "").toString();
            if (!tagsStr.isBlank()) {
                doc.setTags(List.of(tagsStr.split(",")));
            }

            String servicesStr = meta.getOrDefault("serviceNames", "").toString();
            if (!servicesStr.isBlank()) {
                doc.setServiceNames(List.of(servicesStr.split(",")));
            }
        }
        return doc;
    }

    private String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) return "[]";
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> fromJsonArray(String json) {
        if (json == null || json.isBlank() || json.equals("[]")) return List.of();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}
