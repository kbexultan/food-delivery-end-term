package com.fooddelivery.menu.controller;

import com.fooddelivery.menu.dto.MenuItemResponse;
import com.fooddelivery.menu.dto.RestaurantResponse;
import com.fooddelivery.menu.service.MenuService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final MenuService menuService;

    @GetMapping
    public List<RestaurantResponse> getAll() {
        return menuService.getRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantResponse getById(@PathVariable Long id) {
        return menuService.getRestaurant(id);
    }

    @GetMapping("/{id}/menu-items")
    public List<MenuItemResponse> getMenuItems(@PathVariable Long id) {
        return menuService.getMenuItems(id);
    }
}
