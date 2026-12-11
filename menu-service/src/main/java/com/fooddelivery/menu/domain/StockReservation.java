// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Резерв склада под один заказ. id = orderId, поэтому повторная доставка того же
 * OrderCreated находит существующую запись и ничего не делает (идемпотентность).
 * Строки резерва нужны, чтобы при отмене заказа вернуть на склад ровно столько, сколько списали.
 */
@Entity
@Table(name = "stock_reservations")
public class StockReservation {

    @Id
    @Column(name = "order_id")
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @ElementCollection
    @CollectionTable(name = "reservation_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<ReservedItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected StockReservation() {
    }

    private StockReservation(UUID orderId, ReservationStatus status, List<ReservedItem> items) {
        this.orderId = orderId;
        this.status = status;
        this.items = new ArrayList<>(items);
        this.createdAt = Instant.now();
    }

    public static StockReservation reserved(UUID orderId, List<ReservedItem> items) {
        return new StockReservation(orderId, ReservationStatus.RESERVED, items);
    }

    public static StockReservation rejected(UUID orderId) {
        return new StockReservation(orderId, ReservationStatus.REJECTED, List.of());
    }

    public void markReleased() {
        this.status = ReservationStatus.RELEASED;
    }

    public UUID getOrderId() { return orderId; }
    public ReservationStatus getStatus() { return status; }
    public List<ReservedItem> getItems() { return List.copyOf(items); }
}
