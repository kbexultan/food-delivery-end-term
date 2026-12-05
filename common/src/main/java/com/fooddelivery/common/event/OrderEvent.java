package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

/** Fields shared by every domain event that travels through Kafka. */
public interface OrderEvent {
    UUID eventId();
    String eventType();
    Instant occurredAt();
    UUID correlationId();
    UUID orderId();
}
