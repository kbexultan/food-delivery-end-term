package com.fooddelivery.menu.service;

import com.fooddelivery.common.event.OrderCreatedEvent;
import com.fooddelivery.common.event.StockReservedEvent;
import com.fooddelivery.common.event.Topics;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockService {

    private final KafkaTemplate<String, StockReservedEvent> kafkaTemplate;

    public void reserve(OrderCreatedEvent event) {
        kafkaTemplate.send(Topics.STOCK_RESERVED, String.valueOf(event.orderId()),
                new StockReservedEvent(event.orderId()));
    }
}
