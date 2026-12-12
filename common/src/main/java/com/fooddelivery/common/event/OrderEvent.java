package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

public interface OrderEvent {
    UUID eventId();
    String eventType();
    Instant occurredAt();
    String correlationId();
    UUID orderId();
}
