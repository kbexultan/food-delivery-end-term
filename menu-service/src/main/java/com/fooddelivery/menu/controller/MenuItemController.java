package com.fooddelivery.menu.controller;

import com.fooddelivery.menu.dto.MenuItemResponse;
import com.fooddelivery.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuService menuService;

    @GetMapping("/{id}")
    public MenuItemResponse getById(@PathVariable Long id) {
        return menuService.getMenuItem(id);
    }
}
