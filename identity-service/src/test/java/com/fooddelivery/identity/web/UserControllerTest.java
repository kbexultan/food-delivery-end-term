// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.web;

import com.fooddelivery.identity.application.UserNotFoundException;
import com.fooddelivery.identity.application.UserService;
import com.fooddelivery.identity.config.SecurityConfig;
import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserSummary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, UserMapper.class})
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    private final UUID userId = UUID.randomUUID();

    /**
     * jwt() подставляет "готовый" проверенный токен, минуя JwtDecoder.
     * Наш JwtRoleConverter при этом не вызывается, поэтому authority ROLE_x задаём явно.
     */
    private JwtRequestPostProcessor asUser(UUID id, String role) {
        return jwt()
                .jwt(token -> token.subject(id.toString()).claim("role", role).claim("email", "user@food.local"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private User sampleUser() {
        User user = new User(new Email("customer@food.local"), "hash", "Demo Customer", "+77000000003", Role.CUSTOMER);
        ReflectionTestUtils.setField(user, "id", userId);
        return user;
    }

    @Test
    void getMe_withoutToken_returns401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/me"));
    }

    @Test
    void getMe_withGarbageToken_returns401() throws Exception {
        // Здесь работает настоящий JwtDecoder из CommonSecurityConfig: подпись не сходится → 401
        mockMvc.perform(get("/api/v1/users/me").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void getMe_withToken_returnsOwnProfile() throws Exception {
        when(userService.getById(userId)).thenReturn(sampleUser());

        mockMvc.perform(get("/api/v1/users/me").with(asUser(userId, "CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("customer@food.local"));
    }

    @Test
    void updateMe_withInvalidBody_returns400() throws Exception {
        mockMvc.perform(put("/api/v1/users/me").with(asUser(userId, "CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"","phone":"+77000000003"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists());
    }

    @Test
    void getById_asCustomer_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", userId).with(asUser(UUID.randomUUID(), "CUSTOMER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void getById_asAdmin_returnsUser() throws Exception {
        when(userService.getById(userId)).thenReturn(sampleUser());

        mockMvc.perform(get("/api/v1/users/{id}", userId).with(asUser(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()));
    }

    @Test
    void getById_asAdmin_unknownUser_returns404() throws Exception {
        UUID unknownId = UUID.randomUUID();
        when(userService.getById(unknownId)).thenThrow(new UserNotFoundException(unknownId));

        mockMvc.perform(get("/api/v1/users/{id}", unknownId).with(asUser(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isNotFound());
    }

    // ---------- ADMIN-поиск ----------

    @Test
    void search_asCustomer_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/users").with(asUser(userId, "CUSTOMER")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(userService);
    }

    @Test
    void search_asAdmin_passesFiltersAndReturnsPage() throws Exception {
        UserSummary summary = new UserSummary(userId, "customer@food.local", "Demo Customer", Role.CUSTOMER, true,
                Instant.now());
        when(userService.search(eq(Role.CUSTOMER), eq("food"), isNull(), any())).thenReturn(new PageImpl<>(List.of(summary)));

        mockMvc.perform(get("/api/v1/users").param("role", "CUSTOMER").param("email", "food")
                        .with(asUser(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("customer@food.local"))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void search_unknownRole_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/users").param("role", "KING").with(asUser(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isBadRequest());
    }
}
