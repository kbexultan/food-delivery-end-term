// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.common.web;

import org.slf4j.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Correlation id — один id на весь путь запроса: gateway → сервис → Kafka → другой сервис.
 * По нему в логах всех сервисов можно найти всё, что относится к одному запросу.
 *
 * HEADER  — HTTP-заголовок, в котором id ходит между gateway и сервисами;
 * MDC_KEY — ключ в MDC (Mapped Diagnostic Context): logback подставляет его в каждую строку лога
 *           через %X{correlationId} в logging.pattern.level.
 */
public final class CorrelationId {

    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";

    // Только буквы, цифры и дефис, до 64 символов. Иначе клиент мог бы прислать "id" с переводом строки
    // и подделать строки в наших логах (log injection) или раздуть их.
    private static final Pattern VALID = Pattern.compile("[A-Za-z0-9-]{1,64}");

    private CorrelationId() {
    }

    /** id из заголовка, если он нормальный; иначе (нет или мусор) — новый UUID. */
    public static String resolve(String headerValue) {
        if (headerValue != null && VALID.matcher(headerValue).matches()) {
            return headerValue;
        }
        return UUID.randomUUID().toString();
    }

    /** Текущий correlation id из MDC (null, если вызвано вне запроса). */
    public static String current() {
        return MDC.get(MDC_KEY);
    }
}
