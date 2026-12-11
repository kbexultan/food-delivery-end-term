// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.common.test;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * "Запрос от имени пользователя с ролью X" для MockMvc-тестов:
 *
 *   mockMvc.perform(get("/api/v1/orders/my").with(TestUsers.customer(customerId)))
 *
 * jwt() подставляет уже проверенный токен (JwtDecoder не вызывается),
 * поэтому authority ROLE_x задаём явно — так же, как сделал бы JwtRoleConverter.
 */
public final class TestUsers {

    private TestUsers() {
    }

    public static JwtRequestPostProcessor user(UUID id, String role) {
        return jwt()
                .jwt(token -> token
                        .subject(id.toString())
                        .claim("role", role)
                        .claim("email", role.toLowerCase() + "@food.local"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    public static JwtRequestPostProcessor customer(UUID id) {
        return user(id, "CUSTOMER");
    }

    public static JwtRequestPostProcessor owner(UUID id) {
        return user(id, "RESTAURANT_OWNER");
    }

    public static JwtRequestPostProcessor admin(UUID id) {
        return user(id, "ADMIN");
    }
}
