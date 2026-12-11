// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.application;

import com.fooddelivery.common.web.NotFoundException;

import java.util.UUID;

/** Пользователь не найден → HTTP 404 (обрабатывает BaseExceptionHandler из common). */
public class UserNotFoundException extends NotFoundException {

    public UserNotFoundException(UUID id) {
        super("User not found: " + id);
    }
}
