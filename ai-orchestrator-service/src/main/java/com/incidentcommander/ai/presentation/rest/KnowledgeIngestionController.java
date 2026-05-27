package com.incidentcommander.ai.presentation.rest;

import com.incidentcommander.ai.application.service.KnowledgeIngestionService;
import com.incidentcommander.common.dto.KnowledgeDocumentDto;
import com.incidentcommander.common.enums.DocumentType;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * REST endpoint for ingesting knowledge documents into the RAG knowledge base.
 */
@Validated
@RestController
@RequestMapping("/knowledge")
public class KnowledgeIngestionController {

    private final KnowledgeIngestionService service;

    public KnowledgeIngestionController(KnowledgeIngestionService service) {
        this.service = service;
    }

    /**
     * Ingests a new knowledge document (runbook, SOP, architecture doc, etc.)
     * into the vector store for RAG retrieval.
     *
     * @param title        document title
     * @param documentType document type enum value (e.g. RUNBOOK, SOP)
     * @param source       originating system or URL
     * @param content      full document text content
     * @param tags         comma-separated tags (optional)
     * @param serviceNames comma-separated service names this document applies to (optional)
     * @return the ingested document metadata
     */
    @PostMapping(value = "/ingest", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<KnowledgeDocumentDto>> ingestDocument(
            @NotBlank @RequestParam("title") String title,
            @RequestParam("documentType") String documentType,
            @NotBlank @RequestParam("source") String source,
            @NotBlank @RequestParam("content") String content,
            @RequestParam(value = "tags", required = false, defaultValue = "") String tags,
            @RequestParam(value = "serviceNames", required = false, defaultValue = "") String serviceNames) {

        DocumentType docType;
        try {
            docType = DocumentType.valueOf(documentType.toUpperCase());
        } catch (IllegalArgumentException e) {
            docType = DocumentType.INCIDENT_REPORT;
        }

        List<String> tagList = parseCommaList(tags);
        List<String> serviceList = parseCommaList(serviceNames);

        return service.ingest(title, docType, source, content, tagList, serviceList)
                .map(doc -> {
                    UUID id = null;
                    if (doc.getId() != null) {
                        try {
                            id = UUID.fromString(doc.getId());
                        } catch (IllegalArgumentException ignored) {
                            id = UUID.nameUUIDFromBytes(doc.getId().getBytes());
                        }
                    }
                    KnowledgeDocumentDto dto = new KnowledgeDocumentDto(
                            id,
                            doc.getTitle(),
                            doc.getDocumentType(),
                            doc.getSource(),
                            null   // no similarity score for ingestion response
                    );
                    return ResponseEntity.ok(dto);
                });
    }

    private List<String> parseCommaList(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}
