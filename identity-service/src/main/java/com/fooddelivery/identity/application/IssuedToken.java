package com.fooddelivery.identity.application;

/**
 * Результат логина: сам токен и через сколько секунд он истечёт.
 */
public record IssuedToken(String accessToken, long expiresInSeconds) {
}
