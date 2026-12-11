// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.persistence;

import com.fooddelivery.menu.domain.MenuItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByRestaurantIdOrderByIdAsc(Long restaurantId);

    // Позиция именно этого ресторана: чужая позиция → пусто → 404
    Optional<MenuItem> findByIdAndRestaurantId(Long id, Long restaurantId);
}
