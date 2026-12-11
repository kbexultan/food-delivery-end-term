// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web.dto;

import com.fooddelivery.menu.domain.Restaurant;
import java.util.UUID;

public record RestaurantResponse(Long id, String name, String address, UUID ownerId) {

    public static RestaurantResponse from(Restaurant r) {
        return new RestaurantResponse(r.getId(), r.getName(), r.getAddress(), r.getOwnerId());
    }
}
