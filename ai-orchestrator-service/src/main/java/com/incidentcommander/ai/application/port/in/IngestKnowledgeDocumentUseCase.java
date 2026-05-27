package com.incidentcommander.ai.application.port.in;

import com.incidentcommander.ai.domain.model.KnowledgeDocument;
import com.incidentcommander.common.enums.DocumentType;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Inbound port: ingest a new document into the RAG knowledge base.
 */
public interface IngestKnowledgeDocumentUseCase {

    Mono<KnowledgeDocument> ingest(
            String title,
            DocumentType documentType,
            String source,
            String content,
            List<String> tags,
            List<String> serviceNames);
}
