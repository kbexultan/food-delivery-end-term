// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Сколько штук какой позиции зарезервировано под заказ (строка таблицы reservation_items). */
@Embeddable
public class ReservedItem {

    @Column(name = "menu_item_id", nullable = false)
    private Long menuItemId;

    @Column(nullable = false)
    private int quantity;

    protected ReservedItem() {
    }

    public ReservedItem(Long menuItemId, int quantity) {
        this.menuItemId = menuItemId;
        this.quantity = quantity;
    }

    public Long getMenuItemId() { return menuItemId; }
    public int getQuantity() { return quantity; }
}
