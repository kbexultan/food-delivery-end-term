// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

/**
 * menu → order: товар зарезервирован, заказ можно подтверждать.
 * restaurantOwnerId — владелец ресторана: только он (или ADMIN) сможет завершить заказ.
 */
public record StockReserved(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        UUID restaurantOwnerId) implements OrderEvent {

    public static final String TYPE = "StockReserved";

    public static StockReserved of(UUID orderId, String correlationId, UUID restaurantOwnerId) {
        return new StockReserved(UUID.randomUUID(), TYPE, Instant.now(), correlationId, orderId, restaurantOwnerId);
    }
}
