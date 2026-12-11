// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.application;

import com.fooddelivery.common.web.NotFoundException;

import java.util.UUID;

/** Заказа нет ИЛИ он чужой → HTTP 404 (не раскрываем, что чужой заказ существует). */
public class OrderNotFoundException extends NotFoundException {
    public OrderNotFoundException(UUID id) {
        super("Order " + id + " not found");
    }
}
