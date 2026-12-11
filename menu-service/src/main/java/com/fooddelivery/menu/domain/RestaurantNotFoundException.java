// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import com.fooddelivery.common.web.NotFoundException;

public class RestaurantNotFoundException extends NotFoundException {
    public RestaurantNotFoundException(Long id) {
        super("Restaurant " + id + " not found");
    }
}
