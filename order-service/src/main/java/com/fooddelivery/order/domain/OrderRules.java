package com.fooddelivery.order.domain;

import java.math.BigDecimal;
import java.util.Collection;

/** Бизнес-правила заказа без зависимостей от Spring — легко проверяются юнит-тестами. */
public final class OrderRules {

    private OrderRules() {
    }

    /** Все блюда заказа должны быть из ресторана заказа. */
    public static void requireSameRestaurant(Long orderRestaurantId, Collection<Long> itemRestaurantIds) {
        for (Long id : itemRestaurantIds) {
            if (!orderRestaurantId.equals(id)) {
                throw new IllegalArgumentException("All items must belong to restaurant " + orderRestaurantId);
            }
        }
    }

    /** Сумма заказа не меньше минимальной. */
    public static void requireMinimumTotal(BigDecimal total, BigDecimal minimum) {
        if (total.compareTo(minimum) < 0) {
            throw new IllegalArgumentException("Order total " + total + " is below the minimum " + minimum);
        }
    }
}
