package com.fooddelivery.order.application;

public class MenuUnavailableException extends RuntimeException {
    public MenuUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
