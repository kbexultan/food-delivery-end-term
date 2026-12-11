package com.fooddelivery.common.event;

import java.util.List;

public record OrderCreatedEvent(Long orderId, Long restaurantId, List<Item> items) {

    public record Item(Long menuItemId, Integer quantity) {
    }
}
