package com.fooddelivery.order.application.menu;

import com.fooddelivery.order.application.MenuUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Вызовы menu-service под защитой circuit breaker.
 * Сбой (таймаут, 5xx, breaker открыт) → fallback: последние удачные данные из кэша,
 * если их нет — MenuUnavailableException (503). 404 от menu — это ответ, а не сбой: Optional.empty().
 */
public class MenuClient {

    private static final Logger log = LoggerFactory.getLogger(MenuClient.class);

    private final MenuApi api;
    private final CircuitBreaker breaker;
    private final Map<Long, RestaurantInfo> restaurantCache = new ConcurrentHashMap<>();
    private final Map<Long, MenuItemInfo> itemCache = new ConcurrentHashMap<>();

    public MenuClient(MenuApi api) {
        this(api, CircuitBreaker.of("menu-service", CircuitBreakerConfig.custom()
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .build()));
    }

    public MenuClient(MenuApi api, CircuitBreaker breaker) {
        this.api = api;
        this.breaker = breaker;
    }

    public Optional<RestaurantInfo> restaurant(Long id) {
        return call("restaurant " + id, () -> api.restaurant(id), restaurantCache, id);
    }

    public Optional<MenuItemInfo> menuItem(Long id) {
        return call("menu item " + id, () -> api.menuItem(id), itemCache, id);
    }

    private <T> Optional<T> call(String what, Supplier<T> request, Map<Long, T> cache, Long id) {
        Supplier<Optional<T>> guarded = CircuitBreaker.decorateSupplier(breaker, () -> {
            try {
                T value = request.get();
                cache.put(id, value);
                return Optional.of(value);
            } catch (HttpClientErrorException.NotFound e) {
                cache.remove(id);
                return Optional.empty();
            }
        });
        try {
            return guarded.get();
        } catch (RuntimeException e) {
            T cached = cache.get(id);
            if (cached != null) {
                log.warn("menu-service failed for {} ({}), using cached data", what, e.toString());
                return Optional.of(cached);
            }
            throw new MenuUnavailableException("menu-service is unavailable (" + what + ")", e);
        }
    }
}
