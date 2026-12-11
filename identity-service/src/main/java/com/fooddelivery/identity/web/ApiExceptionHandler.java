// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.web;

import com.fooddelivery.common.web.BaseExceptionHandler;
import com.fooddelivery.identity.application.InvalidCredentialsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Ошибки identity в общем формате ProblemDetail.
 * Общие случаи (404 NotFoundException, 409 ConflictException, 400 валидация, 409 @Version и UNIQUE)
 * уже обрабатывает BaseExceptionHandler из common. Здесь только то, что есть только в identity.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends BaseExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(InvalidCredentialsException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }
}
