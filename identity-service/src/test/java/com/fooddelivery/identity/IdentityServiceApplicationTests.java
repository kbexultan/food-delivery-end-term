package com.fooddelivery.identity;

import com.fooddelivery.identity.application.AuthService;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Поднимает весь сервис на настоящем PostgreSQL (в Docker через Testcontainers).
 * Проверяет, что Flyway применил миграции, схема совпала с сущностями (ddl-auto=validate),
 * и seed-пользователи на месте.
 * Если Docker не запущен, тест пропускается (disabledWithoutDocker), а не падает.
 */
@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class IdentityServiceApplicationTests {

    // @ServiceConnection: Spring Boot сам берёт url/логин/пароль из контейнера
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    UserRepository userRepository;

    @Test
    void flywayCreatesSchemaAndSeedsDemoUsers() {
        assertThat(userRepository.count()).isEqualTo(3);

        User admin = userRepository.findByEmail("admin@food.local").orElseThrow();
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.isEnabled()).isTrue();
    }

    @Autowired
    AuthService authService;

    // Проверяем, что BCrypt-хеши в V2__seed_demo_users.sql соответствуют паролям из README
    @Test
    void demoUsersCanLogInWithDocumentedPasswords() {
        assertThat(authService.login("admin@food.local", "Admin123!").accessToken()).isNotBlank();
        assertThat(authService.login("owner@food.local", "Owner123!").accessToken()).isNotBlank();
        assertThat(authService.login("customer@food.local", "Customer123!").accessToken()).isNotBlank();
    }
}
