// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.messaging;

import com.fooddelivery.common.event.StockRejected;
import com.fooddelivery.common.event.StockReserved;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.common.web.CorrelationId;
import com.fooddelivery.order.application.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Ответы menu-service. Если обработка падает (например, заказа нет), DefaultErrorHandler
 * из KafkaTopicsConfig делает 2 повтора и кладёт сообщение в stock-events.DLT.
 */
@Component
@KafkaListener(topics = Topics.STOCK_EVENTS)
public class StockEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(StockEventsConsumer.class);

    private final OrderService orders;

    public StockEventsConsumer(OrderService orders) {
        this.orders = orders;
    }

    @KafkaHandler
    public void handle(StockReserved event) {
        MDC.put(CorrelationId.MDC_KEY, event.correlationId());
        try {
            log.info("StockReserved received for order {}", event.orderId());
            orders.onStockReserved(event.orderId(), event.restaurantOwnerId());
        } finally {
            MDC.remove(CorrelationId.MDC_KEY);
        }
    }

    @KafkaHandler
    public void handle(StockRejected event) {
        MDC.put(CorrelationId.MDC_KEY, event.correlationId());
        try {
            log.info("StockRejected received for order {}: {}", event.orderId(), event.reason());
            orders.onStockRejected(event.orderId(), event.reason());
        } finally {
            MDC.remove(CorrelationId.MDC_KEY);
        }
    }

    @KafkaHandler(isDefault = true)
    public void handleUnknown(Object event) {
        log.warn("Ignoring unknown event on {}: {}", Topics.STOCK_EVENTS, event);
    }
}
