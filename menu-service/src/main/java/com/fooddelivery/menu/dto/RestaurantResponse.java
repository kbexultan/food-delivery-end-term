package com.fooddelivery.menu.dto;

import com.fooddelivery.menu.entity.Restaurant;

public record RestaurantResponse(Long id, String name, String address, String description) {

    public static RestaurantResponse from(Restaurant restaurant) {
        return new RestaurantResponse(restaurant.getId(), restaurant.getName(),
                restaurant.getAddress(), restaurant.getDescription());
    }
}
