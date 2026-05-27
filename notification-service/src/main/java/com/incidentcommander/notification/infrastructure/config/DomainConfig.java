package com.incidentcommander.notification.infrastructure.config;

import com.incidentcommander.notification.domain.service.DeduplicationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration that instantiates pure-domain objects which carry no
 * Spring annotations themselves.
 */
@Configuration
public class DomainConfig {

    @Bean
    public DeduplicationService deduplicationService() {
        return new DeduplicationService();
    }
}
