// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
/**
 * Ответ на логин: { "accessToken": "...", "tokenType": "Bearer", "expiresIn": 900 }.
 * expiresIn — через сколько секунд токен истечёт.
 */
public record TokenResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...") String accessToken,
        @Schema(example = "Bearer") String tokenType,
        @Schema(example = "900", description = "Через сколько секунд токен истечёт") long expiresIn) {
}
