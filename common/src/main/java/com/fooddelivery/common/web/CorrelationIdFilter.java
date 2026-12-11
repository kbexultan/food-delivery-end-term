// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Servlet-фильтр сервисов: берёт X-Correlation-Id из запроса (его ставит gateway),
 * а если заголовка нет или он некорректный (сервис вызвали напрямую) — генерирует новый.
 * Кладёт id в MDC на время запроса и возвращает в заголовке ответа.
 *
 * HIGHEST_PRECEDENCE: срабатывает раньше Spring Security (у него order -100),
 * поэтому даже ответы 401/403 попадают в логи с correlation id.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String correlationId = CorrelationId.resolve(request.getHeader(CorrelationId.HEADER));

        MDC.put(CorrelationId.MDC_KEY, correlationId);
        response.setHeader(CorrelationId.HEADER, correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            // Поток вернётся в пул Tomcat и обслужит другой запрос — чистим, чтобы id не "перетёк"
            MDC.remove(CorrelationId.MDC_KEY);
        }
    }
}
