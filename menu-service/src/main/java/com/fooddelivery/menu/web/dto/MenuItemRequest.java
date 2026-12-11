// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MenuItemRequest(
        @Schema(example = "Margherita") @NotBlank @Size(max = 100) String name,
        @Schema(example = "Tomato, mozzarella, basil") @Size(max = 500) String description,
        @Schema(example = "7.50") @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal price,
        @Schema(example = "50") @Min(0) int stock,
        @Schema(example = "true") boolean available) {
}
