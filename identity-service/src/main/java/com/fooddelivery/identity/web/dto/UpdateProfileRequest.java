package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Schema(example = "Aigerim Sarsenova") @NotBlank @Size(max = 100) String fullName,
        @Schema(example = "+77011234567") @Size(max = 20) String phone) {
}
