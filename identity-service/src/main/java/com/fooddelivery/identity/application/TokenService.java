package com.fooddelivery.identity.application;

import com.fooddelivery.common.security.JwtProperties;
import com.fooddelivery.identity.domain.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Создаёт подписанный JWT access-токен для пользователя.
 */
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public TokenService(JwtEncoder jwtEncoder, JwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    public IssuedToken issueAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.accessTokenTtl());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())         // iss
                .issuedAt(now)                          // iat
                .expiresAt(expiresAt)                   // exp
                .subject(user.getId().toString())       // sub = id пользователя
                .claim("role", user.getRole().name())   // роль, из неё другие сервисы сделают ROLE_<role>
                .claim("email", user.getEmail())
                .build();

        // Явно говорим: подписать HS256 (общим секретным ключом)
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(token, jwtProperties.accessTokenTtl().toSeconds());
    }
}
