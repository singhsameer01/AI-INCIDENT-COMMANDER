package com.incidentcommander.auth.domain.model;

import java.util.Set;
import java.util.UUID;

/**
 * Domain representation of an authenticated user.
 * This is a plain domain class — not a Spring Security class.
 */
public class UserPrincipal {

    private final UUID id;
    private final String username;
    private final String email;
    private final Set<String> roles;
    private final boolean active;

    public UserPrincipal(UUID id, String username, String email, Set<String> roles, boolean active) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = Set.copyOf(roles);
        this.active = active;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Returns {@code true} if this principal holds the given role.
     *
     * @param role the role name to check (e.g. "ROLE_ADMIN")
     */
    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    @Override
    public String toString() {
        return "UserPrincipal{id=" + id + ", username='" + username + "', email='" + email
                + "', roles=" + roles + ", active=" + active + '}';
    }
}
