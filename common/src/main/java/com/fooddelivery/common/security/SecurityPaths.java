package com.fooddelivery.common.security;

/**
 * Пути, открытые без токена в КАЖДОМ сервисе (health-check, метрики, Swagger).
 * Используется в SecurityConfig сервисов: .requestMatchers(SecurityPaths.PUBLIC).permitAll()
 */
public final class SecurityPaths {

    public static final String[] PUBLIC = {
            "/actuator/health/**",
            "/actuator/prometheus",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/error" // страница ошибки Spring: без этого 404/500 превращались бы в 401
    };

    private SecurityPaths() {
    }
}
