// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.gateway;

import com.fooddelivery.common.web.CorrelationId;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Точка входа correlation id: gateway — первое место, куда приходит запрос клиента.
 * Берём X-Correlation-Id клиента (если он корректный) или создаём новый, кладём его в запрос
 * к сервису и в ответ клиенту. Дальше сервисы пишут его в логи и передают в Kafka-события.
 *
 * HIGHEST_PRECEDENCE — раньше Spring Security (его WebFilter имеет order -100),
 * поэтому id есть даже у ответов 401.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = CorrelationId.resolve(
                exchange.getRequest().getHeaders().getFirst(CorrelationId.HEADER));

        exchange.getResponse().getHeaders().set(CorrelationId.HEADER, correlationId);
        ServerWebExchange withId = exchange.mutate()
                .request(request -> request.headers(headers -> headers.set(CorrelationId.HEADER, correlationId)))
                .build();
        return chain.filter(withId);
    }
}
