package com.fooddelivery.order.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        @NotNull Long customerId,
        @NotNull Long restaurantId,
        @NotEmpty @Valid List<Item> items) {

    public record Item(
            @NotNull Long menuItemId,
            @NotBlank String name,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice,
            @Min(1) int quantity) {
    }
}
