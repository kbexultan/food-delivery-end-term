package com.fooddelivery.order.config;

import com.fooddelivery.order.application.OrderPolicy;
import com.fooddelivery.order.application.menu.MenuApi;
import com.fooddelivery.order.application.menu.MenuClient;
import com.fooddelivery.order.application.menu.MenuOrderPolicy;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

/**
 * HTTP-клиент к menu-service: connect timeout 1 с, read timeout 2 с, JWT пользователя пробрасывается дальше.
 * app.menu.validation-enabled=false отключает проверки (интеграционные тесты без menu-service).
 */
@Configuration(proxyBeanMethods = false)
public class MenuClientConfig {

    @Bean
    @ConditionalOnProperty(name = "app.menu.validation-enabled", havingValue = "true", matchIfMissing = true)
    OrderPolicy menuOrderPolicy(@Value("${app.menu.base-url:http://localhost:8083}") String baseUrl,
                                @Value("${app.order.min-amount:5.00}") BigDecimal minAmount) {
        var settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(1))
                .withReadTimeout(Duration.ofSeconds(2));
        RestClient restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .requestInterceptor((request, body, execution) -> {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth instanceof JwtAuthenticationToken jwt) {
                        request.getHeaders().setBearerAuth(jwt.getToken().getTokenValue());
                    }
                    return execution.execute(request, body);
                })
                .build();
        MenuApi api = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build().createClient(MenuApi.class);
        return new MenuOrderPolicy(new MenuClient(api), minAmount);
    }

    @Bean
    @ConditionalOnProperty(name = "app.menu.validation-enabled", havingValue = "false")
    OrderPolicy noOrderPolicy() {
        return OrderPolicy.NONE;
    }
}
