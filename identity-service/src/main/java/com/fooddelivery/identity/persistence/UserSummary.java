package com.fooddelivery.identity.persistence;

import com.fooddelivery.identity.domain.Role;

import java.time.Instant;
import java.util.UUID;

public record UserSummary(UUID id, String email, String fullName, Role role, boolean enabled, Instant createdAt) {
}
