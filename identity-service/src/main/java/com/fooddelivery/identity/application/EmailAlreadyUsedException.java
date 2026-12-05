package com.fooddelivery.identity.application;

/** Email уже занят другим пользователем → HTTP 409 (см. ApiExceptionHandler). */
public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("Email is already in use: " + email);
    }
}
