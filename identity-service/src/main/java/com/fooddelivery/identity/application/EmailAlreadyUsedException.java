// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.application;

import com.fooddelivery.common.web.ConflictException;

/** Email уже занят другим пользователем → HTTP 409 (см. ApiExceptionHandler). */
public class EmailAlreadyUsedException extends ConflictException {

    public EmailAlreadyUsedException(String email) {
        super("Email is already in use: " + email);
    }
}
