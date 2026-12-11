// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.messaging;

import com.fooddelivery.common.event.OrderEvent;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.menu.application.StockEventToPublish;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class StockEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(StockEventPublisher.class);

    private final KafkaTemplate<String, Object> kafka;

    public StockEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    // Только после коммита: если списание со склада откатилось, ответ в order не уйдёт
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(StockEventToPublish e) {
        OrderEvent event = e.event();
        kafka.send(Topics.STOCK_EVENTS, event.orderId().toString(), event)
                .whenComplete((r, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish {} for order {}", event.eventType(), event.orderId(), ex);
                    }
                });
    }
}
