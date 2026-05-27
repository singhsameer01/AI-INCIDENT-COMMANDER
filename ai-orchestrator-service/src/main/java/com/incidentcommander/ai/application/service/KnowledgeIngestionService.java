package com.incidentcommander.ai.application.service;

import com.incidentcommander.ai.application.port.in.IngestKnowledgeDocumentUseCase;
import com.incidentcommander.ai.application.port.in.SearchKnowledgeBaseUseCase;
import com.incidentcommander.ai.application.port.out.KnowledgeDocumentRepositoryPort;
import com.incidentcommander.ai.domain.model.KnowledgeDocument;
import com.incidentcommander.common.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Application service for knowledge base document ingestion and semantic search.
 */
@Service
public class KnowledgeIngestionService implements IngestKnowledgeDocumentUseCase, SearchKnowledgeBaseUseCase {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeIngestionService.class);

    private final KnowledgeDocumentRepositoryPort knowledgeDocumentRepository;

    public KnowledgeIngestionService(KnowledgeDocumentRepositoryPort knowledgeDocumentRepository) {
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
    }

    @Override
    public Mono<KnowledgeDocument> ingest(
            String title,
            DocumentType documentType,
            String source,
            String content,
            List<String> tags,
            List<String> serviceNames) {

        log.info("Ingesting knowledge document: title={} type={}", title, documentType);

        KnowledgeDocument doc = new KnowledgeDocument(title, documentType, source, content, tags, serviceNames);
        return knowledgeDocumentRepository.save(doc)
                .doOnSuccess(saved -> log.info("Successfully ingested document id={}", saved.getId()))
                .doOnError(e -> log.error("Failed to ingest document title={}", title, e));
    }

    @Override
    public Flux<KnowledgeDocument> search(String query, int topK, List<String> serviceNames) {
        log.debug("Searching knowledge base: query='{}' topK={}", query, topK);
        return knowledgeDocumentRepository.findSimilar(query, topK);
    }
}
