package com.fooddelivery.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Настройки JWT, общие для всех сервисов (секция app.jwt в application.yaml).
 * secret          — общий ключ HS256 из переменной JWT_SECRET (минимум 32 байта);
 * issuer          — кто выпустил токен (claim "iss"), проверяется при чтении токена;
 * accessTokenTtl  — время жизни access-токена (нужно только identity, по умолчанию 15 минут).
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
        String secret,
        String issuer,
        @DefaultValue("15m") Duration accessTokenTtl) {

    // Проверяем при старте: с коротким ключом сервис не запустится (fail fast)
    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("app.jwt.secret (env JWT_SECRET) must be at least 32 bytes for HS256");
        }
        if (issuer == null || issuer.isBlank()) {
            throw new IllegalArgumentException("app.jwt.issuer must not be empty");
        }
    }

    /** Ключ для подписи (identity) и проверки (все сервисы) токена алгоритмом HS256. */
    public SecretKey secretKey() {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    // У record toString() по умолчанию печатает все поля. Прячем секрет, чтобы он не попал в логи.
    @Override
    public String toString() {
        return "JwtProperties[secret=***, issuer=" + issuer + ", accessTokenTtl=" + accessTokenTtl + "]";
    }
}
