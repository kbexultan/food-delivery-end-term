package com.fooddelivery.identity.application;

import com.fooddelivery.common.web.ConflictException;

public class EmailAlreadyUsedException extends ConflictException {

    public EmailAlreadyUsedException(String email) {
        super("Email is already in use: " + email);
    }
}
