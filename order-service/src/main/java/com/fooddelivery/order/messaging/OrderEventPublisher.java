package com.fooddelivery.order.messaging;

import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.order.application.OrderCreatedPublishEvent;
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

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedPublishEvent e) {
        OrderCreated event = e.payload();
        // key = orderId keeps all events of one order on one partition (ordering)
        kafka.send(Topics.ORDER_EVENTS, event.orderId().toString(), event)
                .whenComplete((r, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish OrderCreated for order {}", event.orderId(), ex);
                    } else {
                        log.info("Published OrderCreated for order {} to partition {}",
                                event.orderId(), r.getRecordMetadata().partition());
                    }
                });
    }
}
