package com.fooddelivery.identity.config;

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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity                  // включает @PreAuthorize на методах
@Import(CommonSecurityConfig.class)    // JwtDecoder, JwtProperties и SecurityErrorHandler из common
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SecurityErrorHandler securityErrorHandler)
            throws Exception {
        http
                // REST API без cookie-сессий: CSRF-атака невозможна, поэтому CSRF выключаем
                .csrf(csrf -> csrf.disable())
                // Не создаём HTTP-сессию: каждый запрос сам несёт токен
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.PUBLIC).permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .anyRequest().authenticated())
                // Resource server: берёт "Authorization: Bearer <token>", проверяет его JwtDecoder'ом,
                // а JwtRoleConverter превращает claim role в ROLE_<role>
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(JwtRoleConverter.create()))
                        .authenticationEntryPoint(securityErrorHandler)  // токен испорчен/истёк → 401
                        .accessDeniedHandler(securityErrorHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(securityErrorHandler)  // токена нет совсем → 401
                        .accessDeniedHandler(securityErrorHandler));     // роли не хватает → 403
        return http.build();
    }

    // BCrypt: медленный хеш с солью; одинаковые пароли дают разные хеши
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
