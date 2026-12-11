// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.common.web;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Страница результатов в ответе API. Свой record вместо Page из Spring Data:
 * формат JSON стабилен и понятен клиенту, не зависит от внутренностей PageImpl.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
