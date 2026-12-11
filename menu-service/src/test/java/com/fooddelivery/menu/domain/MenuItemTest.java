// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MenuItemTest {

    private MenuItem burger(int stock, boolean available) {
        return new MenuItem(1L, "Burger", null, new BigDecimal("5.00"), stock, available);
    }

    @Test
    void canReserveOnlyWithEnoughStockSamePriceAndAvailable() {
        assertThat(burger(10, true).canReserve(3, new BigDecimal("5.0"))).isTrue();   // 5.0 == 5.00
        assertThat(burger(2, true).canReserve(3, new BigDecimal("5.00"))).isFalse();  // мало на складе
        assertThat(burger(10, true).canReserve(1, new BigDecimal("1.00"))).isFalse(); // чужая цена
        assertThat(burger(10, false).canReserve(1, new BigDecimal("5.00"))).isFalse(); // снято с продажи
    }

    @Test
    void reserveAndReleaseChangeStock() {
        MenuItem item = burger(10, true);
        item.reserve(4);
        assertThat(item.getStock()).isEqualTo(6);
        item.release(4);
        assertThat(item.getStock()).isEqualTo(10);
    }

    @Test
    void stockCannotGoNegative() {
        assertThatThrownBy(() -> burger(1, true).reserve(2)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> burger(-1, true)).isInstanceOf(IllegalArgumentException.class);
    }
}
