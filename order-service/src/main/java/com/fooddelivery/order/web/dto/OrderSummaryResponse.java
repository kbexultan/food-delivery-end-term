// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.order.web.dto;

import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Заказ в списке — без позиций, поэтому items не загружаются (нет N+1). */
public record OrderSummaryResponse(UUID id, Long restaurantId, OrderStatus status,
                                   BigDecimal totalAmount, Instant createdAt) {

    public static OrderSummaryResponse from(Order o) {
        return new OrderSummaryResponse(o.getId(), o.getRestaurantId(), o.getStatus(), o.getTotalAmount(),
                o.getCreatedAt());
    }
}
