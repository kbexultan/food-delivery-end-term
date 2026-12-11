// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI: /swagger-ui.html (или через gateway: http://localhost:8080/swagger-ui.html).
 * bearerAuth — схема "Authorization: Bearer <JWT>": в Swagger UI кнопка Authorize, вставляешь accessToken из /login.
 * security = bearerAuth на всём API; для /auth/** токен не нужен (там он просто игнорируется).
 * Server "/" — запросы "Try it out" идут на тот же адрес, откуда открыт Swagger (сервис или gateway).
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Identity Service API", version = "v1",
                description = "Регистрация, логин (JWT), профиль, адреса, поиск пользователей (ADMIN)"),
        servers = @Server(url = "/"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
