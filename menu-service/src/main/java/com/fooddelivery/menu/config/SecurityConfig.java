package com.fooddelivery.menu.config;

import com.fooddelivery.common.security.CommonSecurityConfig;
import com.fooddelivery.common.security.JwtRoleConverter;
import com.fooddelivery.common.security.SecurityErrorHandler;
import com.fooddelivery.common.security.SecurityPaths;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security menu-service: все эндпоинты требуют валидный JWT (выдаёт identity-service).
 * Роли проверяются на методах контроллеров через @PreAuthorize, например:
 *   @PreAuthorize("hasRole('RESTAURANT_OWNER')")
 * Владение (owner редактирует только свой ресторан) проверяется в application-слое через CurrentUser.get().
 */
@Configuration
@EnableMethodSecurity                  // включает @PreAuthorize
@Import(CommonSecurityConfig.class)    // JwtDecoder, JwtProperties и SecurityErrorHandler из common
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityErrorHandler securityErrorHandler)
            throws Exception {
        http
                .csrf(csrf -> csrf.disable())   // API без cookie → CSRF не нужен
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.PUBLIC).permitAll()   // health, prometheus, swagger
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(JwtRoleConverter.create()))
                        .authenticationEntryPoint(securityErrorHandler)  // токен испорчен/истёк → 401
                        .accessDeniedHandler(securityErrorHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityErrorHandler)  // токена нет → 401
                        .accessDeniedHandler(securityErrorHandler));     // роли не хватает → 403
        return http.build();
    }
}
