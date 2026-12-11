// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.order.config;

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
        info = @Info(title = "Order Service API", version = "v1",
                description = "Заказы: создание (сага с menu через Kafka), просмотр, отмена, завершение"),
        servers = @Server(url = "/"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
