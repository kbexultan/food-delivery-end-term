// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.application;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.menu.domain.Restaurant;
import com.fooddelivery.menu.domain.RestaurantNotFoundException;
import com.fooddelivery.menu.persistence.RestaurantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurants;

    public RestaurantService(RestaurantRepository restaurants) {
        this.restaurants = restaurants;
    }

    @Transactional(readOnly = true)
    public Page<Restaurant> list(Pageable pageable) {
        return restaurants.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Restaurant get(Long id) {
        return restaurants.findById(id).orElseThrow(() -> new RestaurantNotFoundException(id));
    }

    /** Владелец нового ресторана — тот, кто его создаёт (id из JWT). */
    @Transactional
    public Restaurant create(CurrentUser user, String name, String address) {
        return restaurants.save(new Restaurant(user.id(), name, address));
    }

    @Transactional
    public Restaurant update(Long id, CurrentUser user, String name, String address) {
        Restaurant restaurant = loadManaged(id, user);
        restaurant.update(name, address); // dirty checking: UPDATE при коммите, save() не нужен
        return restaurant;
    }

    /**
     * Ресторан, которым пользователь имеет право управлять: свой или любой для ADMIN.
     * Рестораны видны всем, поэтому на чужой отвечаем 403 (а не 404, как с чужими адресами/заказами).
     * AccessDeniedException ловит Spring Security → 403 ProblemDetail (SecurityErrorHandler).
     */
    @Transactional(readOnly = true)
    public Restaurant loadManaged(Long id, CurrentUser user) {
        Restaurant restaurant = get(id);
        if (!user.isAdmin() && !restaurant.isOwnedBy(user.id())) {
            throw new AccessDeniedException("You can manage only your own restaurant");
        }
        return restaurant;
    }
}
