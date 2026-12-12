package com.fooddelivery.order.web;

import com.fooddelivery.common.web.BaseExceptionHandler;
import com.fooddelivery.order.application.MenuUnavailableException;
import com.fooddelivery.order.application.OrderRuleViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
