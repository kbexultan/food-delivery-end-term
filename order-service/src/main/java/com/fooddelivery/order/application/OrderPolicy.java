package com.fooddelivery.order.application;

import java.util.List;

public interface OrderPolicy {

    OrderPolicy NONE = (restaurantId, lines) -> { };

    void validate(Long restaurantId, List<CreateOrderCommand.Line> lines);
}
