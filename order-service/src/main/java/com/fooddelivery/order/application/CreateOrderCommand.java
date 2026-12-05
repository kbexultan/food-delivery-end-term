package com.fooddelivery.order.application;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderCommand(Long customerId, Long restaurantId, List<Line> items) {
    public record Line(Long menuItemId, String name, BigDecimal unitPrice, int quantity) {
    }
}
