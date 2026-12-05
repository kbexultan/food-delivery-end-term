package com.fooddelivery.order.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderTest {

    private Order newOrder() {
        return Order.create(1L, 10L, List.of(
                new OrderItem(1L, "Burger", new BigDecimal("5.50"), 2),
                new OrderItem(2L, "Cola", new BigDecimal("1.00"), 1)));
    }

    @Test
    void newOrderIsPendingWithTotal() {
        Order o = newOrder();
        assertThat(o.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(o.getTotalAmount()).isEqualByComparingTo("12.00");
    }

    @Test
    void pendingCanBeConfirmedThenCompleted() {
        Order o = newOrder();
        o.confirm();
        o.complete();
        assertThat(o.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void completedCannotBeCancelled() {
        Order o = newOrder();
        o.confirm();
        o.complete();
        assertThatThrownBy(() -> o.cancel("x")).isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void pendingCannotBeCompleted() {
        assertThatThrownBy(() -> newOrder().complete()).isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void emptyOrderRejected() {
        assertThatThrownBy(() -> Order.create(1L, 10L, List.of())).isInstanceOf(IllegalArgumentException.class);
    }
}
