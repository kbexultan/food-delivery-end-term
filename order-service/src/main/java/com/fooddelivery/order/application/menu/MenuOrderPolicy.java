package com.fooddelivery.order.application.menu;

import com.fooddelivery.order.application.CreateOrderCommand;
import com.fooddelivery.order.application.OrderPolicy;
import com.fooddelivery.order.application.OrderRuleViolationException;
import com.fooddelivery.order.domain.OrderRules;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Проверяет заказ по данным menu-service и применяет правила из OrderRules. */
public class MenuOrderPolicy implements OrderPolicy {

    private final MenuClient menu;
    private final BigDecimal minAmount;

    public MenuOrderPolicy(MenuClient menu, BigDecimal minAmount) {
        this.menu = menu;
        this.minAmount = minAmount;
    }

    @Override
    public void validate(Long restaurantId, List<CreateOrderCommand.Line> lines) {
        menu.restaurant(restaurantId)
                .orElseThrow(() -> new OrderRuleViolationException("Restaurant " + restaurantId + " not found"));

        List<Long> itemRestaurants = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderCommand.Line line : lines) {
            MenuItemInfo item = menu.menuItem(line.menuItemId()).orElseThrow(
                    () -> new OrderRuleViolationException("Menu item " + line.menuItemId() + " not found"));
            if (!item.available()) {
                throw new OrderRuleViolationException("Menu item " + item.id() + " is not available");
            }
            itemRestaurants.add(item.restaurantId());
            total = total.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        try {
            OrderRules.requireSameRestaurant(restaurantId, itemRestaurants);
            OrderRules.requireMinimumTotal(total, minAmount);
        } catch (IllegalArgumentException e) {
            throw new OrderRuleViolationException(e.getMessage());
        }
    }
}
