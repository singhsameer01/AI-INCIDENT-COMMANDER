package com.incidentcommander.audit.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.incidentcommander.audit.domain.service.HashChainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Registers pure-domain beans and shared infrastructure beans that carry
 * no Spring annotations themselves.
 */
@Configuration
public class DomainConfig {

    /**
     * The {@link HashChainService} is a pure domain service with no Spring
     * annotations; it is wired here as a Spring bean so it can be injected
     * into the application service via constructor injection.
     */
    @Bean
    public HashChainService hashChainService() {
        return new HashChainService();
    }

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
