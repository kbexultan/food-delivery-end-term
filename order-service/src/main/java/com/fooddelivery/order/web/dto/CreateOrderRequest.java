// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Тело POST /api/v1/orders. customerId тут нет: он берётся из JWT,
 * иначе клиент мог бы создать заказ от чужого имени.
 */
public record CreateOrderRequest(
        @Schema(example = "1") @NotNull Long restaurantId,
        @NotEmpty @Size(max = 50) @Valid List<Item> items) {

    public record Item(
            @Schema(example = "1") @NotNull Long menuItemId,
            @Schema(example = "Classic Burger") @NotBlank @Size(max = 255) String name,
            @Schema(example = "5.00", description = "Должна совпадать с ценой в меню, иначе заказ отменится") @NotNull @DecimalMin("0.01") BigDecimal unitPrice,
            @Schema(example = "2") @Min(1) @Max(100) int quantity) {
    }
}
