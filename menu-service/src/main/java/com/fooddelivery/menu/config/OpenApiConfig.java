// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/** Swagger UI с кнопкой Authorize (bearerAuth = JWT из identity-service). См. OpenApiConfig в identity. */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Menu Service API", version = "v1",
                description = "Рестораны и меню; владелец управляет только своим рестораном"),
        servers = @Server(url = "/"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
