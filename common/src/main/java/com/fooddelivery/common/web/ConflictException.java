// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.common.web;

/**
 * Базовое исключение "конфликт с текущим состоянием" → HTTP 409
 * (email занят, лимит адресов, заказ нельзя отменить в этом статусе и т.д.).
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
