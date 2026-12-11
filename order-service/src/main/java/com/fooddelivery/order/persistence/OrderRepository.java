// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.persistence;

import com.fooddelivery.order.domain.Order;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OrderRepository extends JpaRepository<Order, UUID>, JpaSpecificationExecutor<Order> {

    // Заказ вместе с позициями одним запросом (JOIN), без N+1
    @EntityGraph(attributePaths = "items")
    Optional<Order> findWithItemsById(UUID id);

    // Списки отдаём без позиций (OrderSummaryResponse) → один SELECT + COUNT, без N+1
    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);

    Page<Order> findByRestaurantOwnerId(UUID restaurantOwnerId, Pageable pageable);
}
