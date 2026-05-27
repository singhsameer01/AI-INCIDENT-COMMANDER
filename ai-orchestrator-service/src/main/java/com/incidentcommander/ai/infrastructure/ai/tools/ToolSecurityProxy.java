package com.incidentcommander.ai.infrastructure.ai.tools;

import com.incidentcommander.common.exception.SecurityViolationException;
import com.incidentcommander.common.security.SecurityConstants;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

/**
 * Security proxy that enforces role-based access control on AI tool invocations.
 *
 * <p>Destructive or high-impact tools (e.g. {@code executeRemediation}) require
 * at least {@code ROLE_SRE} or {@code ROLE_ADMIN}. All other tools are accessible
 * to any authenticated caller.</p>
 */
@Component
public class ToolSecurityProxy {

    private static final List<String> RESTRICTED_TOOLS = List.of("executeRemediation");

    private final ToolRegistry toolRegistry;

    public ToolSecurityProxy(ToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
    }

    /**
     * Validates that the caller possesses the required role for the requested tool.
     *
     * @param toolName  the name of the tool being invoked
     * @param userRoles the roles assigned to the calling user
     * @throws SecurityViolationException if the tool is restricted and the caller lacks permission
     */
    public void validateToolAccess(String toolName, Collection<String> userRoles) {
        if (RESTRICTED_TOOLS.contains(toolName)) {
            boolean authorized = userRoles != null
                    && (userRoles.contains(SecurityConstants.ROLE_SRE)
                    || userRoles.contains(SecurityConstants.ROLE_ADMIN));
            if (!authorized) {
                throw new SecurityViolationException(
                        "Access denied: tool '" + toolName + "' requires ROLE_SRE or ROLE_ADMIN");
            }
        }
    }

    public ToolRegistry getToolRegistry() {
        return toolRegistry;
    }
}
