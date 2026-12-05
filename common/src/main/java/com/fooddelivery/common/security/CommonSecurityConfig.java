package com.fooddelivery.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Общие security-бины для servlet-сервисов (identity, order, menu).
 * Подключается явно в SecurityConfig сервиса: @Import(CommonSecurityConfig.class).
 * (Пакет com.fooddelivery.common не сканируется сервисами автоматически, поэтому нужен @Import.)
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class CommonSecurityConfig {

    /**
     * Проверяет входящие токены: подпись HS256 общим ключом, срок жизни (exp) и издателя (iss).
     * Если что-то не так → 401 через SecurityErrorHandler.
     */
    @Bean
    public JwtDecoder jwtDecoder(JwtProperties jwtProperties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtProperties.secretKey())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        // Стандартные проверки (exp, nbf) + проверка, что iss совпадает с нашим
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(jwtProperties.issuer()));
        return decoder;
    }

    @Bean
    public SecurityErrorHandler securityErrorHandler(ObjectMapper objectMapper) {
        return new SecurityErrorHandler(objectMapper);
    }
}
