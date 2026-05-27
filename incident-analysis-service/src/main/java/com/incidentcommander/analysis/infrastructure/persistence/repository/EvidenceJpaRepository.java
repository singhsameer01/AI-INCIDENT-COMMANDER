package com.incidentcommander.analysis.infrastructure.persistence.repository;

import com.incidentcommander.analysis.infrastructure.persistence.entity.EvidenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EvidenceJpaRepository extends JpaRepository<EvidenceEntity, UUID> {

    /**
     * Returns all evidence records associated with the given incident identifier.
     *
     * @param incidentId the incident's UUID
     * @return list of evidence entities (may be empty)
     */
    List<EvidenceEntity> findByIncidentId(UUID incidentId);
}
