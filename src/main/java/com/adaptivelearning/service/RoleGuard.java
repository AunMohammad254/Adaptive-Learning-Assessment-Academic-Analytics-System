package com.adaptivelearning.service;

import com.adaptivelearning.exception.AuthorizationException;
import com.adaptivelearning.model.Role;
import com.adaptivelearning.model.User;

import java.util.Arrays;

/**
 * Enforces role-based access control inside the service layer (NFR-05).
 */
public final class RoleGuard {
    private RoleGuard() {}

    public static void requireRole(User actor, Role... allowedRoles) {
        if (actor == null) {
            throw new AuthorizationException("You must be logged in to perform this action.");
        }
        if (!actor.isActive()) {
            throw new AuthorizationException("Your account is deactivated.");
        }
        for (Role allowed : allowedRoles) {
            if (actor.getRole() == allowed) {
                return;
            }
        }
        throw new AuthorizationException("Access denied: requires role " + Arrays.toString(allowedRoles) + ".");
    }
}
