// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.messaging;

import com.fooddelivery.common.event.OrderEvent;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.order.application.OrderEventToPublish;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final KafkaTemplate<String, Object> kafka;

    public OrderEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    // AFTER_COMMIT: в Kafka уходит только то, что точно сохранилось в БД
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(OrderEventToPublish e) {
        OrderEvent event = e.event();
        // key = orderId: все события одного заказа в одной партиции → порядок сохраняется
        kafka.send(Topics.ORDER_EVENTS, event.orderId().toString(), event)
                .whenComplete((r, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish {} for order {}", event.eventType(), event.orderId(), ex);
                    } else {
                        log.info("Published {} for order {} to partition {}",
                                event.eventType(), event.orderId(), r.getRecordMetadata().partition());
                    }
                });
    }
}
