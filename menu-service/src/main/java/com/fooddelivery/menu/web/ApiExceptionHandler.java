// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web;

import com.fooddelivery.common.web.BaseExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** ProblemDetail-ошибки: 404/409/400 — из BaseExceptionHandler (common). */
@RestControllerAdvice
public class ApiExceptionHandler extends BaseExceptionHandler {
}
