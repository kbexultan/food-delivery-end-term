package com.fooddelivery.order.application.menu;

/** Ответ GET /api/v1/restaurants/{id} (menu-service). */
public record RestaurantInfo(Long id, String name) {
}
