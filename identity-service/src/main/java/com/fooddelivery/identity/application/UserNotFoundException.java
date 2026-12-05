package com.fooddelivery.identity.application;

import java.util.UUID;

/** Пользователь не найден → HTTP 404. */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(UUID id) {
        super("User not found: " + id);
    }
}
