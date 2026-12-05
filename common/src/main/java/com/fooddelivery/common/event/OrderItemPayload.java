package com.fooddelivery.common.event;

public record OrderItemPayload(Long menuItemId, int quantity) {
}
