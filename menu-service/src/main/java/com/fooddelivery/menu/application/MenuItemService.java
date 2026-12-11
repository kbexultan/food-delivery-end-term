// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.application;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.menu.domain.MenuItem;
import com.fooddelivery.menu.domain.MenuItemNotFoundException;
import com.fooddelivery.menu.persistence.MenuItemRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MenuItemService {

    private final MenuItemRepository items;
    private final RestaurantService restaurantService;

    public MenuItemService(MenuItemRepository items, RestaurantService restaurantService) {
        this.items = items;
        this.restaurantService = restaurantService;
    }

    @Transactional(readOnly = true)
    public List<MenuItem> menu(Long restaurantId) {
        restaurantService.get(restaurantId); // нет ресторана → 404, а не пустой список
        return items.findByRestaurantIdOrderByIdAsc(restaurantId);
    }

    @Transactional(readOnly = true)
    public MenuItem get(Long itemId) {
        return items.findById(itemId).orElseThrow(() -> new MenuItemNotFoundException(itemId));
    }

    @Transactional
    public MenuItem add(Long restaurantId, CurrentUser user, MenuItemData data) {
        restaurantService.loadManaged(restaurantId, user);
        return items.save(new MenuItem(restaurantId, data.name(), data.description(), data.price(),
                data.stock(), data.available()));
    }

    @Transactional
    public MenuItem update(Long restaurantId, Long itemId, CurrentUser user, MenuItemData data) {
        restaurantService.loadManaged(restaurantId, user);
        MenuItem item = load(restaurantId, itemId);
        item.update(data.name(), data.description(), data.price(), data.stock(), data.available());
        return item;
    }

    @Transactional
    public void delete(Long restaurantId, Long itemId, CurrentUser user) {
        restaurantService.loadManaged(restaurantId, user);
        items.delete(load(restaurantId, itemId));
    }

    private MenuItem load(Long restaurantId, Long itemId) {
        return items.findByIdAndRestaurantId(itemId, restaurantId)
                .orElseThrow(() -> new MenuItemNotFoundException(itemId));
    }

    /** Поля позиции меню (из запроса), чтобы не передавать 5 параметров по отдельности. */
    public record MenuItemData(String name, String description, BigDecimal price, int stock, boolean available) {
    }
}
