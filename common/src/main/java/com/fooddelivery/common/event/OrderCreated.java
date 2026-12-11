// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** order → menu: заказ создан, зарезервируй товар. */
public record OrderCreated(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        UUID customerId,
        Long restaurantId,
        BigDecimal totalAmount,
        List<OrderItemPayload> items) implements OrderEvent {

    public static final String TYPE = "OrderCreated";

    public static OrderCreated of(UUID orderId, String correlationId, UUID customerId, Long restaurantId,
                                  BigDecimal totalAmount, List<OrderItemPayload> items) {
        return new OrderCreated(UUID.randomUUID(), TYPE, Instant.now(), correlationId, orderId,
                customerId, restaurantId, totalAmount, items);
    }
}
