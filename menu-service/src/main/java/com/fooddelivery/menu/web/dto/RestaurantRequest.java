// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RestaurantRequest(
        @Schema(example = "Pizza Place") @NotBlank @Size(max = 100) String name,
        @Schema(example = "Astana, Turan 1") @NotBlank @Size(max = 200) String address) {
}
