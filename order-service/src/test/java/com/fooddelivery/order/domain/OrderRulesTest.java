package com.fooddelivery.order.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderRulesTest {

    @Test
    void sameRestaurantPasses() {
        assertThatCode(() -> OrderRules.requireSameRestaurant(1L, List.of(1L, 1L))).doesNotThrowAnyException();
    }

    @Test
    void itemFromAnotherRestaurantRejected() {
        assertThatThrownBy(() -> OrderRules.requireSameRestaurant(1L, List.of(1L, 2L)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void totalAtMinimumPasses() {
        assertThatCode(() -> OrderRules.requireMinimumTotal(new BigDecimal("5.00"), new BigDecimal("5.00")))
                .doesNotThrowAnyException();
    }

    @Test
    void totalBelowMinimumRejected() {
        assertThatThrownBy(() -> OrderRules.requireMinimumTotal(new BigDecimal("4.99"), new BigDecimal("5.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
