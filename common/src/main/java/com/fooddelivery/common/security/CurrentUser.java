package com.fooddelivery.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public record CurrentUser(UUID id, String role, String email) {

    public static final String CUSTOMER = "CUSTOMER";
    public static final String RESTAURANT_OWNER = "RESTAURANT_OWNER";
    public static final String ADMIN = "ADMIN";

    public static CurrentUser from(Jwt jwt) {
        return new CurrentUser(
                UUID.fromString(jwt.getSubject()),
                jwt.getClaimAsString(JwtRoleConverter.ROLE_CLAIM),
                jwt.getClaimAsString("email"));
    }

    public static CurrentUser get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated user with JWT in security context");
        }
        return from(jwt);
    }

    public boolean hasRole(String expectedRole) {
        return expectedRole.equals(role);
    }

    public boolean isAdmin() {
        return hasRole(ADMIN);
    }
}
