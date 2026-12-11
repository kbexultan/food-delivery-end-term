package com.fooddelivery.menu.repository;

import com.fooddelivery.menu.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
