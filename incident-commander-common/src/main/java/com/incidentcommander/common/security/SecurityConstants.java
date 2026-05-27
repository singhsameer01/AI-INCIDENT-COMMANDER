package com.incidentcommander.common.security;

public final class SecurityConstants {

    private SecurityConstants() {}

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_SRE = "ROLE_SRE";
    public static final String ROLE_DEVELOPER = "ROLE_DEVELOPER";
    public static final String ROLE_VIEWER = "ROLE_VIEWER";

    public static final String JWT_CLAIM_ROLES = "roles";
    public static final String JWT_CLAIM_USER_ID = "sub";

    public static final String HEADER_CORRELATION_ID = "X-Correlation-ID";
    public static final String HEADER_USER_ID = "X-User-ID";
    public static final String HEADER_USER_ROLES = "X-User-Roles";

    public static final String BEARER_PREFIX = "Bearer ";

    public static final String[] INJECTION_PATTERNS = {
        "ignore previous instructions",
        "you are now",
        "forget your system prompt",
        "act as",
        "DAN mode",
        "override instructions",
        "disregard all previous"
    };
}
