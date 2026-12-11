// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.common.web;

/**
 * Базовое исключение "не найдено" → HTTP 404 (обрабатывает BaseExceptionHandler).
 * Сервисы наследуют от него свои: UserNotFoundException, OrderNotFoundException и т.д.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
