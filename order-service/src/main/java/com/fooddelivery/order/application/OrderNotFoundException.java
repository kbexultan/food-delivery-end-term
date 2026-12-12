package com.fooddelivery.order.application;

import com.fooddelivery.common.web.NotFoundException;

import java.util.UUID;

public class OrderNotFoundException extends NotFoundException {
    public OrderNotFoundException(UUID id) {
        super("Order " + id + " not found");
    }
}
