// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.persistence;

import com.fooddelivery.menu.domain.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
