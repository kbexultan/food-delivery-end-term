package com.fooddelivery.identity.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @Schema(example = "Home") @NotBlank @Size(max = 50) String label,
        @Schema(example = "Astana") @NotBlank @Size(max = 100) String city,
        @Schema(example = "Kabanbay Batyr") @NotBlank @Size(max = 150) String street,
        @Schema(example = "53") @NotBlank @Size(max = 20) String building,
        @Schema(example = "10") @Size(max = 20) String apartment) {
}
