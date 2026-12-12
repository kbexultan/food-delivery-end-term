package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "customer@food.local") @NotBlank @Email String email,
        @Schema(example = "Customer123!") @NotBlank String password) {
}
