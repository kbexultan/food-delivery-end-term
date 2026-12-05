package com.fooddelivery.identity.config;

import com.fooddelivery.common.security.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Бины для ВЫДАЧИ токенов. Выдаёт токены только identity-service,
 * остальные сервисы их только проверяют.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class) // создаёт бин JwtProperties из секции app.jwt
public class JwtConfig {

    // Подписывает токен общим секретным ключом (HMAC). Алгоритм HS256 указываем в заголовке в TokenService.
    @Bean
    public JwtEncoder jwtEncoder(JwtProperties jwtProperties) {
        return new NimbusJwtEncoder(new ImmutableSecret<SecurityContext>(jwtProperties.secretKey()));
    }
}
