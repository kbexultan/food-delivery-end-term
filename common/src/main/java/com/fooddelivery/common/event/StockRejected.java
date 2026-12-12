package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

public record StockRejected(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        String correlationId,
        UUID orderId,
        String reason) implements OrderEvent {

    public static final String TYPE = "StockRejected";

    public static StockRejected of(UUID orderId, String correlationId, String reason) {
        return new StockRejected(UUID.randomUUID(), TYPE, Instant.now(), correlationId, orderId, reason);
    }
}
