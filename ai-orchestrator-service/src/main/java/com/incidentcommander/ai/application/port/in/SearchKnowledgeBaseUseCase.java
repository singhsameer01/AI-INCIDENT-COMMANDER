package com.incidentcommander.ai.application.port.in;

import com.incidentcommander.ai.domain.model.KnowledgeDocument;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Inbound port: search the RAG knowledge base for relevant documents.
 */
public interface SearchKnowledgeBaseUseCase {

    Flux<KnowledgeDocument> search(String query, int topK, List<String> serviceNames);
}
