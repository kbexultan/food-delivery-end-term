package com.fooddelivery.menu.web;

import com.fooddelivery.menu.application.MenuItemService;
import com.fooddelivery.menu.web.dto.MenuItemResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/menu-items")
public class MenuItemLookupController {

    private final MenuItemService service;

    public MenuItemLookupController(MenuItemService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public MenuItemResponse get(@PathVariable Long id) {
        return MenuItemResponse.from(service.get(id));
    }
}
