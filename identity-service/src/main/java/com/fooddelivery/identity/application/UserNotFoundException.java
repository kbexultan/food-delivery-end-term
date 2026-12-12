package com.fooddelivery.identity.application;

import com.fooddelivery.common.web.NotFoundException;

import java.util.UUID;

public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(UUID id) {
        super("User not found: " + id);
    }
}
