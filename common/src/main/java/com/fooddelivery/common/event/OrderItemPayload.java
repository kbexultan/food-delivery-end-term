package com.fooddelivery.common.event;

import java.math.BigDecimal;

public record OrderItemPayload(Long menuItemId, int quantity, BigDecimal unitPrice) {
}
