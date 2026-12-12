package com.fooddelivery.order.application;

import com.fooddelivery.common.event.OrderEvent;

public record OrderEventToPublish(OrderEvent event) {
}
