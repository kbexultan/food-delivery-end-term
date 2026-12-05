package com.fooddelivery.identity.web;

import com.fooddelivery.identity.application.AuthService;
import com.fooddelivery.identity.application.EmailAlreadyUsedException;
import com.fooddelivery.identity.application.InvalidCredentialsException;
import com.fooddelivery.identity.application.IssuedToken;
import com.fooddelivery.identity.config.SecurityConfig;
import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @WebMvcTest поднимает только web-слой (контроллер, @RestControllerAdvice, security),
 * без БД. AuthService заменён моком.
 */
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, UserMapper.class})
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AuthService authService;

    @Test
    void register_returns201WithLocation() throws Exception {
        User user = new User(new Email("new@food.local"), "hash", "New User", "+77001234567", Role.CUSTOMER);
        UUID id = UUID.randomUUID();
        ReflectionTestUtils.setField(user, "id", id);
        when(authService.register(eq("new@food.local"), eq("Secret123!"), eq("New User"), eq("+77001234567"), eq(Role.CUSTOMER)))
                .thenReturn(user);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"new@food.local","password":"Secret123!","fullName":"New User",
                                 "phone":"+77001234567","role":"CUSTOMER"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/users/" + id))
                .andExpect(jsonPath("$.email").value("new@food.local"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void register_withTakenEmail_returns409() throws Exception {
        when(authService.register(any(), any(), any(), any(), any()))
                .thenThrow(new EmailAlreadyUsedException("taken@food.local"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"taken@food.local","password":"Secret123!","fullName":"X","role":"CUSTOMER"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void register_withInvalidBody_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"not-an-email","password":"short","fullName":"","role":"CUSTOMER"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists())
                .andExpect(jsonPath("$.errors.fullName").exists());
    }

    @Test
    void login_returnsToken() throws Exception {
        when(authService.login("customer@food.local", "Customer123!")).thenReturn(new IssuedToken("jwt-token", 900));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"customer@food.local","password":"Customer123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900));
    }

    @Test
    void login_withWrongPassword_returns401() throws Exception {
        when(authService.login(any(), any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"customer@food.local","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }
}
