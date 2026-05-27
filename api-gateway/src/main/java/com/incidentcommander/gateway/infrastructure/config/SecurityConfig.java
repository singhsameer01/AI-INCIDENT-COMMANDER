package com.incidentcommander.gateway.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.header.ReferrerPolicyServerHttpHeadersWriter;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/actuator/health/**", "/health/ai").permitAll()
                .pathMatchers("/api/v1/telemetry/**").hasAnyRole("SRE", "ADMIN", "DEVELOPER")
                .pathMatchers("/api/v1/incidents/**").authenticated()
                .pathMatchers("/api/v1/remediation/**").hasAnyRole("SRE", "ADMIN")
                .pathMatchers("/api/v1/audit/**").hasAnyRole("SRE", "ADMIN")
                .pathMatchers("/api/v1/ai/**").authenticated()
                .pathMatchers("/api/v1/knowledge/**").hasRole("ADMIN")
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> {})
            )
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.deny())
                .contentTypeOptions(Customizer.withDefaults())
                .httpStrictTransportSecurity(hsts -> hsts
                    .includeSubdomains(true)
                    .maxAgeInSeconds(31536000)
                    .preload(true))
                .cache(cache -> cache.disable())
                .xssProtection(Customizer.withDefaults())
                .contentSecurityPolicy(csp -> csp
                    .policyDirectives("default-src 'self'; frame-ancestors 'none'"))
                .referrerPolicy(referrer -> referrer
                    .policy(ReferrerPolicyServerHttpHeadersWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
            )
            .build();
    }
}
