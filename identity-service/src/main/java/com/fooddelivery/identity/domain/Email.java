package com.fooddelivery.identity.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Value object "Email".
 * Создать объект можно только с корректным адресом, и он всегда в нижнем регистре.
 * Поэтому в User никогда не попадёт "Admin@Food.Local" и "admin@food.local" как два разных email.
 */
public record Email(String value) {

    // Простая проверка: что-то@что-то.что-то, без пробелов
    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Email must not be empty");
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
    }
}
