package com.incidentcommander.audit.infrastructure.persistence.repository;

import com.incidentcommander.audit.infrastructure.persistence.entity.AuditRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link AuditRecordEntity}.
 */
public interface AuditRecordJpaRepository extends JpaRepository<AuditRecordEntity, UUID> {

    /**
     * Returns the most recently persisted audit record by {@code occurredAt} timestamp.
     */
    Optional<AuditRecordEntity> findTopByOrderByOccurredAtDesc();

    /**
     * Paged query with optional filter predicates.
     * A {@code null} parameter value is treated as "no filter for this field".
     */
    @Query("SELECT a FROM AuditRecordEntity a WHERE " +
           "(:actorId IS NULL OR a.actorId = :actorId) AND " +
           "(:eventType IS NULL OR a.eventType = :eventType) AND " +
           "(:resourceType IS NULL OR a.resourceType = :resourceType) AND " +
           "(:from IS NULL OR a.occurredAt >= :from) AND " +
           "(:to IS NULL OR a.occurredAt <= :to) " +
           "ORDER BY a.occurredAt DESC")
    Page<AuditRecordEntity> findByFilters(
            @Param("actorId") String actorId,
            @Param("eventType") String eventType,
            @Param("resourceType") String resourceType,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);
}
