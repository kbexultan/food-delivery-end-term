// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.web;

import com.fooddelivery.common.web.BaseExceptionHandler;
import com.fooddelivery.order.application.MenuUnavailableException;
import com.fooddelivery.order.application.OrderRuleViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Ошибки в формате ProblemDetail. Всё нужное уже в BaseExceptionHandler (common):
 * OrderNotFoundException → 404 (NotFoundException), InvalidOrderStateException → 409 (ConflictException),
 * валидация → 400. Здесь только включаем его для order-service.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends BaseExceptionHandler {

    @ExceptionHandler(OrderRuleViolationException.class)
    ProblemDetail ruleViolation(OrderRuleViolationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(MenuUnavailableException.class)
    ProblemDetail menuUnavailable(MenuUnavailableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
    }
}
