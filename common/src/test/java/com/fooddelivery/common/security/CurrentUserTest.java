package com.fooddelivery.common.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CurrentUserTest {

    private final UUID userId = UUID.randomUUID();
    private final Jwt jwt = Jwt.withTokenValue("token")
            .header("alg", "HS256")
            .subject(userId.toString())
            .claim("role", "ADMIN")
            .claim("email", "admin@food.local")
            .build();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void readsIdRoleAndEmailFromJwt() {
        CurrentUser user = CurrentUser.from(jwt);

        assertThat(user.id()).isEqualTo(userId);
        assertThat(user.role()).isEqualTo("ADMIN");
        assertThat(user.email()).isEqualTo("admin@food.local");
        assertThat(user.isAdmin()).isTrue();
        assertThat(user.hasRole(CurrentUser.CUSTOMER)).isFalse();
    }

    @Test
    void getReadsFromSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        assertThat(CurrentUser.get().id()).isEqualTo(userId);
    }

    @Test
    void getWithoutAuthenticationThrows() {
        assertThatThrownBy(CurrentUser::get).isInstanceOf(IllegalStateException.class);
    }
}
