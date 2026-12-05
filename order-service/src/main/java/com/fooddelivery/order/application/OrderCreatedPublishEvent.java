package com.fooddelivery.order.application;

import com.fooddelivery.common.event.OrderCreated;

/** In-process event, relayed to Kafka only after the DB transaction has committed. */
public record OrderCreatedPublishEvent(OrderCreated payload) {
}
