package com.fooddelivery.identity.application;

import com.fooddelivery.common.security.JwtProperties;
import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Выдаём токен настоящим NimbusJwtEncoder и читаем его обратно NimbusJwtDecoder тем же ключом:
 * так проверяем, что подпись HS256 и все claims на месте.
 */
class TokenServiceTest {

    // Случайный ключ на каждый запуск, в коде нет никакого секрета
    private final JwtProperties properties = new JwtProperties(
            UUID.randomUUID() + "" + UUID.randomUUID(), "food-delivery-test", Duration.ofMinutes(15));

    private final TokenService tokenService = new TokenService(
            new NimbusJwtEncoder(new ImmutableSecret<>(properties.secretKey())), properties);

    @Test
    void issuedTokenContainsExpectedClaims() {
        User user = new User(new Email("owner@food.local"), "hash", "Owner", null, Role.RESTAURANT_OWNER);
        UUID userId = UUID.randomUUID();
        ReflectionTestUtils.setField(user, "id", userId); // в реальности id выставляет Hibernate при сохранении

        IssuedToken issued = tokenService.issueAccessToken(user);

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(properties.secretKey())
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        Jwt jwt = decoder.decode(issued.accessToken());

        assertThat(jwt.getSubject()).isEqualTo(userId.toString());
        assertThat(jwt.getClaimAsString("role")).isEqualTo("RESTAURANT_OWNER");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("owner@food.local");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("food-delivery-test");
        assertThat(jwt.getIssuedAt()).isNotNull();
        assertThat(jwt.getExpiresAt()).isEqualTo(jwt.getIssuedAt().plus(Duration.ofMinutes(15)));
        assertThat(issued.expiresInSeconds()).isEqualTo(900);
    }
}
