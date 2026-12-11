// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.application;

import com.fooddelivery.common.event.OrderEvent;

/** Ответ для order-service; StockEventPublisher отправит его в Kafka после коммита транзакции. */
public record StockEventToPublish(OrderEvent event) {
}
