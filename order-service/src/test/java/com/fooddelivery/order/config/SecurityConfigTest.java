package com.fooddelivery.order.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Проверяем сам SecurityConfig на тестовом контроллере (настоящие контроллеры пишет владелец сервиса).
 * @WebMvcTest не поднимает БД и Kafka — только web-слой и security.
 */
@WebMvcTest(controllers = SecurityConfigTest.TestController.class)
@Import({SecurityConfig.class, SecurityConfigTest.TestController.class})
@ActiveProfiles("test")
class SecurityConfigTest {

    @RestController
    static class TestController {

        @GetMapping("/test/any-user")
        String anyUser() {
            return "ok";
        }

        @GetMapping("/test/admin-only")
        @PreAuthorize("hasRole('ADMIN')")
        String adminOnly() {
            return "ok";
        }
    }

    @Autowired
    MockMvc mockMvc;

    private JwtRequestPostProcessor asUser(String role) {
        return jwt()
                .jwt(token -> token.subject(UUID.randomUUID().toString()).claim("role", role))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void withoutToken_returns401ProblemDetail() throws Exception {
        mockMvc.perform(get("/test/any-user"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void withGarbageToken_returns401() throws Exception {
        mockMvc.perform(get("/test/any-user").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void withToken_returns200() throws Exception {
        mockMvc.perform(get("/test/any-user").with(asUser("CUSTOMER")))
                .andExpect(status().isOk());
    }

    @Test
    void preAuthorize_wrongRole_returns403() throws Exception {
        mockMvc.perform(get("/test/admin-only").with(asUser("CUSTOMER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void preAuthorize_rightRole_returns200() throws Exception {
        mockMvc.perform(get("/test/admin-only").with(asUser("ADMIN")))
                .andExpect(status().isOk());
    }
}
