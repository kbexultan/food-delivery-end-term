// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.web;

import com.fooddelivery.common.web.BaseExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Ошибки в формате ProblemDetail. Всё нужное уже в BaseExceptionHandler (common):
 * OrderNotFoundException → 404 (NotFoundException), InvalidOrderStateException → 409 (ConflictException),
 * валидация → 400. Здесь только включаем его для order-service.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends BaseExceptionHandler {
}
