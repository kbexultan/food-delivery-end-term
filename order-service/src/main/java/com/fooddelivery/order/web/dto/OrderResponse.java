// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.web.dto;

import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id, UUID customerId, Long restaurantId, OrderStatus status,
        BigDecimal totalAmount, String cancelReason, Instant createdAt, List<Item> items) {

    public record Item(Long menuItemId, String name, BigDecimal unitPrice, int quantity) {
    }

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomerId(), o.getRestaurantId(), o.getStatus(),
                o.getTotalAmount(), o.getCancelReason(), o.getCreatedAt(),
                o.getItems().stream()
                        .map(i -> new Item(i.getMenuItemId(), i.getItemName(), i.getUnitPrice(), i.getQuantity()))
                        .toList());
    }
}
