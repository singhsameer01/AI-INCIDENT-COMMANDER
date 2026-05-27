package com.incidentcommander.audit.infrastructure.config;

import com.incidentcommander.audit.infrastructure.persistence.repository.AuditRecordJpaRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * JPA infrastructure configuration: enables repository scanning and
 * declarative transaction management.
 */
@Configuration
@EnableJpaRepositories(basePackageClasses = AuditRecordJpaRepository.class)
@EnableTransactionManagement
public class JpaConfig {
}
