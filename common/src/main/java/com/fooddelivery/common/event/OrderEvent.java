// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.common.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Поля, общие для всех событий, которые ходят через Kafka.
 * correlationId — тот же X-Correlation-Id, что пришёл в HTTP-запросе: по нему в логах
 * order и menu видно всю цепочку одного заказа.
 */
public interface OrderEvent {
    UUID eventId();
    String eventType();
    Instant occurredAt();
    String correlationId();
    UUID orderId();
}
