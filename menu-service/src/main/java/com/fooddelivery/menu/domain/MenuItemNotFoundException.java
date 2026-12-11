// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import com.fooddelivery.common.web.NotFoundException;

public class MenuItemNotFoundException extends NotFoundException {
    public MenuItemNotFoundException(Long id) {
        super("Menu item " + id + " not found");
    }
}
