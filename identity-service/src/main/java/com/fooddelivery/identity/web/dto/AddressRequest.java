// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Тело запроса POST и PUT /api/v1/users/me/addresses.
 * Длины совпадают с колонками в V1__create_users_and_addresses.sql.
 */
public record AddressRequest(
        @Schema(example = "Home") @NotBlank @Size(max = 50) String label,
        @Schema(example = "Astana") @NotBlank @Size(max = 100) String city,
        @Schema(example = "Kabanbay Batyr") @NotBlank @Size(max = 150) String street,
        @Schema(example = "53") @NotBlank @Size(max = 20) String building,
        @Schema(example = "10") @Size(max = 20) String apartment) {
}
