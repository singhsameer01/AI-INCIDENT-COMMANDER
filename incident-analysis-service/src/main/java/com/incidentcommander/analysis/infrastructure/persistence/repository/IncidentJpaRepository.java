package com.incidentcommander.analysis.infrastructure.persistence.repository;

import com.incidentcommander.analysis.infrastructure.persistence.entity.IncidentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface IncidentJpaRepository extends JpaRepository<IncidentEntity, UUID> {

    @Query("SELECT i FROM IncidentEntity i WHERE " +
           "(:severity IS NULL OR i.severity = :severity) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:service IS NULL OR i.primaryService = :service) AND " +
           "(:from IS NULL OR i.detectedAt >= :from) AND " +
           "(:to IS NULL OR i.detectedAt <= :to)")
    Page<IncidentEntity> findAllWithFilters(
            @Param("severity") String severity,
            @Param("status") String status,
            @Param("service") String service,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    List<IncidentEntity> findByStatusInAndDetectedAtAfter(List<String> statuses, Instant after);
}
