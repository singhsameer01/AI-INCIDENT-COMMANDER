package com.incidentcommander.remediation.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.incidentcommander.remediation.infrastructure.persistence.repository")
@EnableTransactionManagement
public class JpaConfig {
}
