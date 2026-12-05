package com.fooddelivery.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

/**
 * Кто делает запрос: id, роль и email из проверенного JWT.
 *
 * В контроллере:          CurrentUser user = CurrentUser.from(jwt);   // jwt из @AuthenticationPrincipal Jwt jwt
 * В сервисе (application): CurrentUser user = CurrentUser.get();      // из SecurityContextHolder
 *
 * Пример проверки владения в order-service:
 *   if (!order.getCustomerId().equals(CurrentUser.get().id())) throw new OrderNotFoundException(id);
 */
public record CurrentUser(UUID id, String role, String email) {

    public static final String CUSTOMER = "CUSTOMER";
    public static final String RESTAURANT_OWNER = "RESTAURANT_OWNER";
    public static final String ADMIN = "ADMIN";

    public static CurrentUser from(Jwt jwt) {
        return new CurrentUser(
                UUID.fromString(jwt.getSubject()),          // sub = id пользователя
                jwt.getClaimAsString(JwtRoleConverter.ROLE_CLAIM),
                jwt.getClaimAsString("email"));
    }

    // SecurityContextHolder хранит аутентификацию текущего запроса (её туда положил фильтр resource server)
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
