package com.incidentcommander.ai.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * JPA configuration: enables JPA repositories and declarative transaction management.
 *
 * <p>Repository scanning is scoped to the persistence package to keep the Spring
 * context focused and avoid unintended bean discovery in other packages.</p>
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.incidentcommander.ai.infrastructure.persistence.repository")
@EnableTransactionManagement
public class JpaConfig {
    // Spring Boot auto-configures EntityManagerFactory and DataSource.
    // This class activates the JPA repository scan and transaction management.
}
