// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.common.test;

import com.fooddelivery.common.security.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.time.Instant;
import java.util.UUID;

/**
 * Настоящий подписанный JWT для интеграционных тестов order/menu (там нет identity, чтобы залогиниться).
 * Подписываем тем же ключом из JwtProperties, что проверяет сервис → токен проходит JwtDecoder,
 * как будто его выдал identity-service.
 */
public final class TestTokens {

    private TestTokens() {
    }

    public static String issue(JwtProperties props, UUID userId, String role) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(props.issuer())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .subject(userId.toString())
                .claim("role", role)
                .claim("email", role.toLowerCase() + "@food.local")
                .build();
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<SecurityContext>(props.secretKey()));
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
