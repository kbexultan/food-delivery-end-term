package com.fooddelivery.order.application.menu;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

/** Декларативный HTTP-клиент к menu-service (@HttpExchange). Всего два вызова. */
@HttpExchange("/api/v1")
public interface MenuApi {

    @GetExchange("/restaurants/{id}")
    RestaurantInfo restaurant(@PathVariable Long id);

    @GetExchange("/menu-items/{id}")
    MenuItemInfo menuItem(@PathVariable Long id);
}
