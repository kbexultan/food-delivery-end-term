package com.fooddelivery.identity.web.dto;

/**
 * Ответ на логин: { "accessToken": "...", "tokenType": "Bearer", "expiresIn": 900 }.
 * expiresIn — через сколько секунд токен истечёт.
 */
public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
