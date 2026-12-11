package com.fooddelivery.order.application;

import java.util.List;

/** Проверки перед созданием заказа. Бросает исключение, если заказ создавать нельзя. */
public interface OrderPolicy {

    OrderPolicy NONE = (restaurantId, lines) -> { };

    void validate(Long restaurantId, List<CreateOrderCommand.Line> lines);
}
