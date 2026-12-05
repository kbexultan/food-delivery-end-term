package com.fooddelivery.gateway.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Секция app.cors: один разрешённый origin фронтенда (переменная CORS_ALLOWED_ORIGIN).
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(String allowedOrigin) {

    public CorsProperties {
        if (allowedOrigin == null || allowedOrigin.isBlank()) {
            throw new IllegalArgumentException("app.cors.allowed-origin (env CORS_ALLOWED_ORIGIN) must be set");
        }
    }
}
