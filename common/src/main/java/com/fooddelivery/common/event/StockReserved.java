package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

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
