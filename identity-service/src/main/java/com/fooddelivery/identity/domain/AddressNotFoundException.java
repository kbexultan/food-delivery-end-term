package com.fooddelivery.identity.domain;

import com.fooddelivery.common.web.NotFoundException;

import java.util.UUID;

public class AddressNotFoundException extends NotFoundException {

    public AddressNotFoundException(UUID addressId) {
        super("Address not found: " + addressId);
    }
}
