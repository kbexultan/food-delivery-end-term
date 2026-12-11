package com.fooddelivery.order.application;

import com.fooddelivery.order.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;

/** Необязательные фильтры поиска заказов: null = фильтр не применяется. */
public record OrderSearchCriteria(OrderStatus status, Long restaurantId, Instant from, Instant to,
                                  BigDecimal minTotal, BigDecimal maxTotal) {
}
