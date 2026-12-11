// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.common.event;

import java.math.BigDecimal;

/** Позиция заказа в событии. unitPrice menu-service сверяет с текущей ценой в меню. */
public record OrderItemPayload(Long menuItemId, int quantity, BigDecimal unitPrice) {
}
