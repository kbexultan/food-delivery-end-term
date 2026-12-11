// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.order.application;

import com.fooddelivery.common.event.OrderEvent;

/**
 * Событие внутри процесса (Spring ApplicationEvent). OrderEventPublisher отправит его в Kafka
 * только ПОСЛЕ коммита транзакции: если запись в БД откатится, в Kafka ничего не уйдёт.
 */
public record OrderEventToPublish(OrderEvent event) {
}
