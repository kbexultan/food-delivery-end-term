package com.fooddelivery.menu.service;

import com.fooddelivery.menu.dto.MenuItemResponse;
import com.fooddelivery.menu.dto.RestaurantResponse;
import com.fooddelivery.menu.repository.MenuItemRepository;
import com.fooddelivery.menu.repository.RestaurantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public List<RestaurantResponse> getRestaurants() {
        return restaurantRepository.findAll().stream().map(RestaurantResponse::from).toList();
    }

    public RestaurantResponse getRestaurant(Long id) {
        return restaurantRepository.findById(id).map(RestaurantResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<MenuItemResponse> getMenuItems(Long restaurantId) {
        getRestaurant(restaurantId);
        return menuItemRepository.findByRestaurantId(restaurantId).stream()
                .map(MenuItemResponse::from).toList();
    }

    public MenuItemResponse getMenuItem(Long id) {
        return menuItemRepository.findById(id).map(MenuItemResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
