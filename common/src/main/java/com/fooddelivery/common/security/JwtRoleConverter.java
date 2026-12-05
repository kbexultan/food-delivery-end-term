package com.fooddelivery.common.security;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Превращает claim "role" из токена в право (authority) Spring Security:
 * "role": "ADMIN"  →  ROLE_ADMIN
 * Благодаря префиксу ROLE_ работают hasRole('ADMIN') и @PreAuthorize("hasRole('ADMIN')").
 * Имя пользователя (authentication.getName()) остаётся из claim "sub", то есть это id пользователя.
 */
public final class JwtRoleConverter {

    public static final String ROLE_CLAIM = "role";

    private JwtRoleConverter() {
    }

    public static JwtAuthenticationConverter create() {
        // Стандартный конвертер Spring: по умолчанию читает claim "scope" и даёт префикс "SCOPE_".
        // Перенастраиваем на наш claim "role" и префикс "ROLE_".
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName(ROLE_CLAIM);
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return converter;
    }
}
