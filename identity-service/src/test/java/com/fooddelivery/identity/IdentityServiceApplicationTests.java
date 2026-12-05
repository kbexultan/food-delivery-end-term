package com.fooddelivery.identity;

import com.fooddelivery.identity.application.AuthService;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import com.fooddelivery.identity.web.dto.TokenResponse;
import com.fooddelivery.identity.web.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Поднимает весь сервис на случайном порту и настоящем PostgreSQL (в Docker через Testcontainers).
 * Flyway применяет миграции, Hibernate проверяет схему (ddl-auto=validate).
 * Если Docker не запущен, тесты пропускаются (disabledWithoutDocker), а не падают.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class IdentityServiceApplicationTests {

    // @ServiceConnection: Spring Boot сам берёт url/логин/пароль из контейнера
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    UserRepository userRepository;

    @Autowired
    AuthService authService;

    @Autowired
    TestRestTemplate rest; // настоящий HTTP-клиент, ходит на наш сервис

    @Test
    void flywayCreatesSchemaAndSeedsDemoUsers() {
        User admin = userRepository.findByEmail("admin@food.local").orElseThrow();
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.isEnabled()).isTrue();
        assertThat(userRepository.findByEmail("owner@food.local")).isPresent();
        assertThat(userRepository.findByEmail("customer@food.local")).isPresent();
    }

    // Проверяем, что BCrypt-хеши в V2__seed_demo_users.sql соответствуют паролям из README
    @Test
    void demoUsersCanLogInWithDocumentedPasswords() {
        assertThat(authService.login("admin@food.local", "Admin123!").accessToken()).isNotBlank();
        assertThat(authService.login("owner@food.local", "Owner123!").accessToken()).isNotBlank();
        assertThat(authService.login("customer@food.local", "Customer123!").accessToken()).isNotBlank();
    }

    // Главный сценарий: register → login → GET /users/me с полученным токеном
    @Test
    void registerThenLoginThenGetMe() {
        ResponseEntity<UserResponse> registered = rest.postForEntity("/api/v1/auth/register",
                Map.of("email", "IT.User@Food.Local", "password", "Secret123!",
                        "fullName", "IT User", "role", "CUSTOMER"),
                UserResponse.class);
        assertThat(registered.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(registered.getHeaders().getLocation()).hasToString("/api/v1/users/" + registered.getBody().id());
        assertThat(registered.getBody().email()).isEqualTo("it.user@food.local"); // нормализован Email

        ResponseEntity<TokenResponse> login = rest.postForEntity("/api/v1/auth/login",
                Map.of("email", "it.user@food.local", "password", "Secret123!"),
                TokenResponse.class);
        assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(login.getBody().tokenType()).isEqualTo("Bearer");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(login.getBody().accessToken());
        ResponseEntity<UserResponse> me = rest.exchange("/api/v1/users/me", HttpMethod.GET,
                new HttpEntity<>(headers), UserResponse.class);
        assertThat(me.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(me.getBody().id()).isEqualTo(registered.getBody().id());
        assertThat(me.getBody().role()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void registerWithTakenEmailReturns409() {
        ResponseEntity<String> response = rest.postForEntity("/api/v1/auth/register",
                Map.of("email", "customer@food.local", "password", "Secret123!",
                        "fullName", "Copy", "role", "CUSTOMER"),
                String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void getMeWithoutTokenReturns401() {
        ResponseEntity<String> response = rest.getForEntity("/api/v1/users/me", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
