// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.common.test;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Базовый класс интеграционных тестов с настоящим PostgreSQL в Docker.
 *
 *   @SpringBootTest
 *   class MyIntegrationTest extends PostgresTestBase { ... }
 *
 * @ServiceConnection — Spring Boot сам берёт url/логин/пароль из контейнера.
 * Если Docker не запущен, тесты пропускаются, а не падают.
 * Профиль test: случайный JWT-ключ из src/test/resources/application-test.yaml сервиса.
 */
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
public abstract class PostgresTestBase {

    @Container
    @ServiceConnection
    protected static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
}
