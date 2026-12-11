package com.fooddelivery.order.application.menu;

import java.math.BigDecimal;

/** Ответ GET /api/v1/menu-items/{id} (menu-service). */
public record MenuItemInfo(Long id, Long restaurantId, String name, BigDecimal price, boolean available) {
}
