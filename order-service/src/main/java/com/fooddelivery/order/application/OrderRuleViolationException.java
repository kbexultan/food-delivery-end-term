package com.fooddelivery.order.application;

/** Нарушено бизнес-правило заказа → HTTP 422. */
public class OrderRuleViolationException extends RuntimeException {
    public OrderRuleViolationException(String message) {
        super(message);
    }
}
