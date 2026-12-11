// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web.dto;

import com.fooddelivery.menu.domain.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(Long id, Long restaurantId, String name, String description,
                               BigDecimal price, int stock, boolean available) {

    public static MenuItemResponse from(MenuItem i) {
        return new MenuItemResponse(i.getId(), i.getRestaurantId(), i.getName(), i.getDescription(),
                i.getPrice(), i.getStock(), i.isAvailable());
    }
}
