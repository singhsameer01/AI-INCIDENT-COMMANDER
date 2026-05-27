package com.incidentcommander.ai.infrastructure.persistence.repository;

import com.incidentcommander.ai.infrastructure.persistence.entity.KnowledgeDocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link KnowledgeDocumentEntity}.
 */
@Repository
public interface KnowledgeDocumentJpaRepository extends JpaRepository<KnowledgeDocumentEntity, UUID> {

    List<KnowledgeDocumentEntity> findByServiceNamesContaining(String serviceName);
}
