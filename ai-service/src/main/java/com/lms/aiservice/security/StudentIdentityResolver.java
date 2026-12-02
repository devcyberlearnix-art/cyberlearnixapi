package com.lms.aiservice.security;

import com.lms.aiservice.exception.UnauthorizedAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StudentIdentityResolver {

    /**
     * Resolves the authenticated student's unique UUID exclusively from the trusted
     * Spring Security context (derived from a validated JWT).
     * NEVER trusts user-supplied user IDs from request query or request body.
     */
    public UUID getAuthenticatedStudentId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedAccessException("Authentication required: no valid identity found in security context");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UUID uuid) {
            return uuid;
        }

        if (principal instanceof String principalStr) {
            try {
                return UUID.fromString(principalStr);
            } catch (IllegalArgumentException e) {
                throw new UnauthorizedAccessException("Invalid student principal identifier in security context");
            }
        }

        throw new UnauthorizedAccessException("Unable to resolve authenticated student identity");
    }

    /**
     * Resolves the authenticated user's role from the security context.
     */
    public String getAuthenticatedRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null || authentication.getAuthorities().isEmpty()) {
            return "ROLE_STUDENT";
        }
        return authentication.getAuthorities().iterator().next().getAuthority();
    }
}

