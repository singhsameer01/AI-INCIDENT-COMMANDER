package com.incidentcommander.auth.presentation.rest;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Exposes the public JWK Set so that resource servers can verify JWT signatures
 * without calling the Authorization Server's built-in JWKS endpoint.
 *
 * <p>Accessible at {@code GET /.well-known/jwks.json} — this path is whitelisted
 * in {@link com.incidentcommander.auth.infrastructure.config.SecurityConfig} and
 * does not require authentication.
 */
@RestController
@RequestMapping("/.well-known")
public class JwksController {

    private final JWKSource<SecurityContext> jwkSource;

    public JwksController(JWKSource<SecurityContext> jwkSource) {
        this.jwkSource = jwkSource;
    }

    /**
     * Returns the public portion of the JWK Set as a JSON object.
     *
     * @return a map representation of {@link JWKSet#toPublicJWKSet()}
     */
    @GetMapping(value = "/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> jwks() throws Exception {
        JWKSet jwkSet = JWKSet.load(
                jwkSource.get(new com.nimbusds.jose.jwk.JWKSelector(
                        new com.nimbusds.jose.jwk.JWKMatcher.Builder().build()), null));
        return jwkSet.toPublicJWKSet().toJSONObject();
    }
}
