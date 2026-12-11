// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.messaging;

import com.fooddelivery.common.event.OrderCancelled;
import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.common.web.CorrelationId;
import com.fooddelivery.menu.application.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * События order-service. Ошибка обработки → 2 повтора → order-events.DLT
 * (DefaultErrorHandler из KafkaTopicsConfig в common).
 */
@Component
@KafkaListener(topics = Topics.ORDER_EVENTS)
public class OrderEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventsConsumer.class);

    private final StockService stockService;

    public OrderEventsConsumer(StockService stockService) {
        this.stockService = stockService;
    }

    @KafkaHandler
    public void handle(OrderCreated event) {
        MDC.put(CorrelationId.MDC_KEY, event.correlationId()); // тот же id, что в логах order-service
        try {
            log.info("OrderCreated received for order {}", event.orderId());
            stockService.reserve(event);
        } finally {
            MDC.remove(CorrelationId.MDC_KEY);
        }
    }

    @KafkaHandler
    public void handle(OrderCancelled event) {
        MDC.put(CorrelationId.MDC_KEY, event.correlationId());
        try {
            log.info("OrderCancelled received for order {}", event.orderId());
            stockService.release(event);
        } finally {
            MDC.remove(CorrelationId.MDC_KEY);
        }
    }

    @KafkaHandler(isDefault = true)
    public void handleUnknown(Object event) {
        log.warn("Ignoring unknown event on {}: {}", Topics.ORDER_EVENTS, event);
    }
}
