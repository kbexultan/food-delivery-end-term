package com.fooddelivery.order.application;

/** menu-service недоступен, а свежих данных в кэше нет → HTTP 503. */
public class MenuUnavailableException extends RuntimeException {
    public MenuUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
