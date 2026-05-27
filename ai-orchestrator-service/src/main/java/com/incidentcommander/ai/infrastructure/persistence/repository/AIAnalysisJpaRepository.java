package com.incidentcommander.ai.infrastructure.persistence.repository;

import com.incidentcommander.ai.infrastructure.persistence.entity.AIAnalysisEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link AIAnalysisEntity}.
 */
@Repository
public interface AIAnalysisJpaRepository extends JpaRepository<AIAnalysisEntity, UUID> {

    List<AIAnalysisEntity> findByIncidentId(String incidentId);
}
