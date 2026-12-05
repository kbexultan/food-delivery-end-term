package com.fooddelivery.identity.web.dto;

import com.fooddelivery.identity.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Тело запроса POST /api/v1/auth/register.
 * Аннотации проверяются, потому что в контроллере стоит @Valid. Ошибка даёт 400.
 */
public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        // BCrypt учитывает только первые 72 байта пароля, поэтому max = 72
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Size(max = 100) String fullName,
        @Size(max = 20) String phone,
        @NotNull Role role) {
}
