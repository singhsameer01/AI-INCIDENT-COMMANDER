package com.incidentcommander.auth.presentation.rest;

import com.incidentcommander.auth.domain.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/**
 * REST endpoint that allows callers to revoke a JWT access token.
 *
 * <p>On a successful revocation the token's {@code jti} is added to the Redis
 * blacklist with a TTL equal to the token's remaining validity period so that
 * Redis entries are automatically cleaned up after the token would have expired
 * anyway.
 *
 * <p>Endpoint: {@code POST /auth/revoke}
 * <br>Required header: {@code Authorization: Bearer <token>}
 */
@RestController
@RequestMapping("/auth")
public class TokenRevocationController {

    private final TokenService tokenService;
    private final JwtDecoder jwtDecoder;

    public TokenRevocationController(TokenService tokenService, JwtDecoder jwtDecoder) {
        this.tokenService = tokenService;
        this.jwtDecoder = jwtDecoder;
    }

    /**
     * Revokes the JWT supplied in the {@code Authorization} header.
     *
     * @param authorizationHeader the raw {@code Authorization} header value
     * @return 200 OK with a confirmation message, or 400 Bad Request if the token is
     *         missing / invalid
     */
    @PostMapping("/revoke")
    public Mono<ResponseEntity<Map<String, String>>> revoke(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return Mono.just(ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "Missing or malformed Authorization header. Expected: Bearer <token>")));
        }

        String rawToken = authorizationHeader.substring(7).trim();

        Jwt jwt;
        try {
            jwt = jwtDecoder.decode(rawToken);
        } catch (JwtException ex) {
            return Mono.just(ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "Invalid token: " + ex.getMessage())));
        }

        String jti = jwt.getId();
        if (jti == null || jti.isBlank()) {
            return Mono.just(ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "Token does not contain a jti claim and cannot be revoked")));
        }

        // Compute the remaining TTL so the Redis key expires when the token would have anyway.
        Instant expiresAt = jwt.getExpiresAt();
        Duration ttl = (expiresAt != null)
                ? Duration.between(Instant.now(), expiresAt)
                : Duration.ofHours(8); // fallback: match max refresh-token TTL

        if (ttl.isNegative() || ttl.isZero()) {
            // Token already expired — no need to blacklist it.
            return Mono.just(ResponseEntity.ok(
                    Map.of("message", "Token is already expired; no action taken")));
        }

        return tokenService.blacklist(jti, ttl)
                .map(success -> {
                    if (Boolean.TRUE.equals(success)) {
                        return ResponseEntity.ok(
                                Map.of("message", "Token revoked successfully", "jti", jti));
                    } else {
                        return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .<Map<String, String>>body(
                                        Map.of("error", "Failed to store revocation in Redis"));
                    }
                });
    }
}
