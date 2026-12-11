// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Позиция меню со складским остатком (stock).
 * Ссылается на ресторан по id (restaurantId), без JPA-связи: это отдельный агрегат,
 * и при выводе меню ресторан не подгружается (нет лишних запросов).
 * @Version: два заказа одновременно уменьшают stock → второй получит конфликт и Kafka повторит обработку.
 */
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private boolean available;

    @Version
    private Long version;

    protected MenuItem() {
    }

    public MenuItem(Long restaurantId, String name, String description, BigDecimal price, int stock, boolean available) {
        this.restaurantId = restaurantId;
        update(name, description, price, stock, available);
    }

    public void update(String name, String description, BigDecimal price, int stock, boolean available) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.available = available;
    }

    /** Можно ли продать quantity штук по цене unitPrice (клиент не может подсунуть свою цену). */
    public boolean canReserve(int quantity, BigDecimal unitPrice) {
        return available && stock >= quantity && price.compareTo(unitPrice) == 0;
    }

    public void reserve(int quantity) {
        if (quantity > stock) {
            throw new IllegalStateException("Not enough stock for item " + id);
        }
        stock -= quantity;
    }

    public void release(int quantity) {
        stock += quantity;
    }

    public Long getId() { return id; }
    public Long getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public boolean isAvailable() { return available; }
}
