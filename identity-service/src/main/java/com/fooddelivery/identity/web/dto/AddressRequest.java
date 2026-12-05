package com.fooddelivery.identity.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Тело запроса POST и PUT /api/v1/users/me/addresses.
 * Длины совпадают с колонками в V1__create_users_and_addresses.sql.
 */
public record AddressRequest(
        @NotBlank @Size(max = 50) String label,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 150) String street,
        @NotBlank @Size(max = 20) String building,
        @Size(max = 20) String apartment) {
}
