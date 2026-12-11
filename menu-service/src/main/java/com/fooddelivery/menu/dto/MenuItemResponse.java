package com.fooddelivery.menu.dto;

import com.fooddelivery.menu.entity.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(Long id, Long restaurantId, String name, String description,
                               BigDecimal price, boolean available) {

    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getRestaurant().getId(), item.getName(),
                item.getDescription(), item.getPrice(), item.isAvailable());
    }
}
