// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.domain;

import com.fooddelivery.common.web.ConflictException;

/** Недопустимый переход статуса (например, отменить COMPLETED) → HTTP 409. */
public class InvalidOrderStateException extends ConflictException {
    public InvalidOrderStateException(OrderStatus from, OrderStatus to) {
        super("Cannot move order from " + from + " to " + to);
    }
}
