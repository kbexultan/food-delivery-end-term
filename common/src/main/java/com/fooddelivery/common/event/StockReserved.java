package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

public record StockReserved(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        UUID correlationId,
        UUID orderId) implements OrderEvent {

    public static final String TYPE = "StockReserved";

    public static StockReserved of(UUID orderId, UUID correlationId) {
        return new StockReserved(UUID.randomUUID(), TYPE, Instant.now(), correlationId, orderId);
    }
}
