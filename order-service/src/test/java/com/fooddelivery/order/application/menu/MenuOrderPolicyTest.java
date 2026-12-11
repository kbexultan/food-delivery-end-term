package com.fooddelivery.order.application.menu;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fooddelivery.order.application.CreateOrderCommand.Line;
import com.fooddelivery.order.application.OrderRuleViolationException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenuOrderPolicyTest {

    private MenuClient menu;
    private MenuOrderPolicy policy;

    @BeforeEach
    void setUp() {
        menu = mock(MenuClient.class);
        policy = new MenuOrderPolicy(menu, new BigDecimal("5.00"));
        when(menu.restaurant(10L)).thenReturn(Optional.of(new RestaurantInfo(10L, "R")));
        when(menu.menuItem(1L)).thenReturn(Optional.of(new MenuItemInfo(1L, 10L, "Burger", new BigDecimal("5.00"), true)));
        when(menu.menuItem(2L)).thenReturn(Optional.of(new MenuItemInfo(2L, 99L, "Pizza", new BigDecimal("8.00"), true)));
        when(menu.menuItem(3L)).thenReturn(Optional.of(new MenuItemInfo(3L, 10L, "Soup", new BigDecimal("3.00"), false)));
    }

    private Line line(long id, String price, int qty) {
        return new Line(id, "x", new BigDecimal(price), qty);
    }

    @Test
    void validOrderPasses() {
        assertThatCode(() -> policy.validate(10L, List.of(line(1, "5.00", 1)))).doesNotThrowAnyException();
    }

    @Test
    void unknownRestaurantRejected() {
        when(menu.restaurant(11L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> policy.validate(11L, List.of(line(1, "5.00", 1))))
                .isInstanceOf(OrderRuleViolationException.class);
    }

    @Test
    void itemFromAnotherRestaurantRejected() {
        assertThatThrownBy(() -> policy.validate(10L, List.of(line(1, "5.00", 1), line(2, "8.00", 1))))
                .isInstanceOf(OrderRuleViolationException.class).hasMessageContaining("restaurant");
    }

    @Test
    void unavailableItemRejected() {
        assertThatThrownBy(() -> policy.validate(10L, List.of(line(3, "3.00", 5))))
                .isInstanceOf(OrderRuleViolationException.class).hasMessageContaining("not available");
    }

    @Test
    void belowMinimumRejected() {
        assertThatThrownBy(() -> policy.validate(10L, List.of(line(1, "1.00", 1))))
                .isInstanceOf(OrderRuleViolationException.class).hasMessageContaining("minimum");
    }
}
