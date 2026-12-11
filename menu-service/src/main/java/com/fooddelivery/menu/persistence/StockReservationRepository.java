// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.persistence;

import com.fooddelivery.menu.domain.StockReservation;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockReservationRepository extends JpaRepository<StockReservation, UUID> {
}
