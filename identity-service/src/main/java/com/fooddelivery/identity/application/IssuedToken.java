package com.fooddelivery.identity.application;

public record IssuedToken(String accessToken, long expiresInSeconds) {
}
