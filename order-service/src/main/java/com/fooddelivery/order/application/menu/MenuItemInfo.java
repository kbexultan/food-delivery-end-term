package com.fooddelivery.order.application.menu;

import java.math.BigDecimal;

public record MenuItemInfo(Long id, Long restaurantId, String name, BigDecimal price, boolean available) {
}
