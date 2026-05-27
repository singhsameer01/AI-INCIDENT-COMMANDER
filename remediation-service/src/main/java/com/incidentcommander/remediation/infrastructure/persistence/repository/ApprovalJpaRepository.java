package com.incidentcommander.remediation.infrastructure.persistence.repository;

import com.incidentcommander.remediation.infrastructure.persistence.entity.ApprovalRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApprovalJpaRepository extends JpaRepository<ApprovalRequestEntity, UUID> {

    Optional<ApprovalRequestEntity> findByRemediationActionId(String remediationActionId);
}
