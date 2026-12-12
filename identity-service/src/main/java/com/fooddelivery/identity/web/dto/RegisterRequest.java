package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fooddelivery.identity.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Schema(example = "new.user@example.com") @NotBlank @Email @Size(max = 255) String email,
        @Schema(example = "Secret123!") @NotBlank @Size(min = 8, max = 72) String password,
        @Schema(example = "Aigerim Sarsenova") @NotBlank @Size(max = 100) String fullName,
        @Schema(example = "+77011234567") @Size(max = 20) String phone,
        @Schema(example = "CUSTOMER", description = "CUSTOMER или RESTAURANT_OWNER (ADMIN нельзя)") @NotNull Role role) {
}
