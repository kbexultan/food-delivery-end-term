// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.application;

import java.math.BigDecimal;
import java.util.List;

/** Данные для создания заказа. customerId сюда НЕ входит: он берётся из JWT в контроллере. */
public record CreateOrderCommand(Long restaurantId, List<Line> items) {
    public record Line(Long menuItemId, String name, BigDecimal unitPrice, int quantity) {
    }
}
