// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

/**
 * order → menu: заказ отменён (клиентом или админом). Компенсация саги:
 * если товар уже был зарезервирован, menu возвращает его на склад.
 */
public record OrderCancelled(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        String reason) implements OrderEvent {

    public static final String TYPE = "OrderCancelled";

    public static OrderCancelled of(UUID orderId, String correlationId, String reason) {
        return new OrderCancelled(UUID.randomUUID(), TYPE, Instant.now(), correlationId, orderId, reason);
    }
}
