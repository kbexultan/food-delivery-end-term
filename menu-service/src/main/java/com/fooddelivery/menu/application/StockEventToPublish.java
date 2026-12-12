package com.fooddelivery.menu.application;

import com.fooddelivery.common.event.OrderEvent;

public record StockEventToPublish(OrderEvent event) {
}
