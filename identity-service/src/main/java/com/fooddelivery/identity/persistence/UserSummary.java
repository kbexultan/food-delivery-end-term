// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.persistence;

import com.fooddelivery.identity.domain.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Проекция для списка пользователей (ADMIN-поиск): только нужные колонки.
 * Hibernate создаёт её прямо из SELECT (constructor expression в JPQL), сущность User не загружается,
 * адреса не трогаются → один запрос на страницу, без N+1. passwordHash сюда не попадает.
 */
public record UserSummary(UUID id, String email, String fullName, Role role, boolean enabled, Instant createdAt) {
}
