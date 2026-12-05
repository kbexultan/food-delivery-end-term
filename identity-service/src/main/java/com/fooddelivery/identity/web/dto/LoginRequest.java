package com.fooddelivery.identity.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Тело запроса POST /api/v1/auth/login. */
public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
}
