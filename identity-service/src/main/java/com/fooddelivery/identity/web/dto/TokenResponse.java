package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
public record TokenResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String accessToken,
        @Schema(example = "Bearer") String tokenType,
        @Schema(example = "900", description = "Через сколько секунд токен истечёт") long expiresIn) {
}
