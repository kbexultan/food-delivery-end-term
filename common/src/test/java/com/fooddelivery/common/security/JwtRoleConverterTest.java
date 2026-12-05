package com.fooddelivery.common.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtRoleConverterTest {

    @Test
    void roleClaimBecomesRoleAuthorityAndSubjectBecomesName() {
        String userId = UUID.randomUUID().toString();
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject(userId)
                .claim("role", "RESTAURANT_OWNER")
                .build();

        AbstractAuthenticationToken authentication = JwtRoleConverter.create().convert(jwt);

        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_RESTAURANT_OWNER");
        assertThat(authentication.getName()).isEqualTo(userId);
    }
}
