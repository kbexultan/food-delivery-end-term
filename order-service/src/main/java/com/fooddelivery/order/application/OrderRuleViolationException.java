package com.fooddelivery.order.application;

public class OrderRuleViolationException extends RuntimeException {
    public OrderRuleViolationException(String message) {
        super(message);
    }
}
