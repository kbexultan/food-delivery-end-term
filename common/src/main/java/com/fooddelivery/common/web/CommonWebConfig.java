// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.common.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Общие web-бины для servlet-сервисов (identity, order, menu).
 * Подключается в классе приложения: @Import(CommonWebConfig.class).
 */
@Configuration
public class CommonWebConfig {

    // Бин типа Filter Spring Boot сам регистрирует в Tomcat (порядок берёт из @Order на классе)
    @Bean
    public CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }
}
