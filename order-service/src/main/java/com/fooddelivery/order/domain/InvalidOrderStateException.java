package com.fooddelivery.order.domain;

public class InvalidOrderStateException extends RuntimeException {
    public InvalidOrderStateException(OrderStatus from, OrderStatus to) {
        super("Cannot move order from " + from + " to " + to);
    }
}
