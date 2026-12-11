package com.fooddelivery.menu.listener;

import com.fooddelivery.common.event.OrderCreatedEvent;
import com.fooddelivery.common.event.Topics;
import com.fooddelivery.menu.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final StockService stockService;

    @KafkaListener(topics = Topics.ORDER_CREATED)
    public void handle(OrderCreatedEvent event) {
        stockService.reserve(event);
    }
}
