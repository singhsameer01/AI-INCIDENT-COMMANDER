package com.incidentcommander.remediation.infrastructure.persistence.repository;

import com.incidentcommander.remediation.infrastructure.persistence.entity.RemediationActionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RemediationJpaRepository extends JpaRepository<RemediationActionEntity, UUID> {

    List<RemediationActionEntity> findByIncidentId(String incidentId);

    List<RemediationActionEntity> findByStatus(String status);
}
