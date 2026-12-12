package com.fooddelivery.order.domain;

import com.fooddelivery.common.web.ConflictException;

public class InvalidOrderStateException extends ConflictException {
    public InvalidOrderStateException(OrderStatus from, OrderStatus to) {
        super("Cannot move order from " + from + " to " + to);
    }
}
