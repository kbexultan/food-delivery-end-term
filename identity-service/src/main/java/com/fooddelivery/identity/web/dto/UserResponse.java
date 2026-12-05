package com.fooddelivery.identity.web.dto;

import com.fooddelivery.identity.domain.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Пользователь в ответах API. Здесь нет passwordHash и version:
 * наружу отдаём только то, что нужно клиенту.
 */
public record UserResponse(
        UUID id,
        String email,
        String fullName,
        String phone,
        Role role,
        boolean enabled,
        Instant createdAt) {
}
