package com.fooddelivery.identity.application;

/**
 * Неверный email или пароль → HTTP 401.
 * Сообщение одинаковое в обоих случаях, чтобы нельзя было узнать, зарегистрирован ли email.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
