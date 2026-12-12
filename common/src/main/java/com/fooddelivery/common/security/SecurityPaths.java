package com.fooddelivery.common.security;

public final class SecurityPaths {

    public static final String[] PUBLIC = {
            "/actuator/health/**",
            "/actuator/prometheus",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/error"
    };

    private SecurityPaths() {
    }
}
