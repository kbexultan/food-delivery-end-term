// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu;

import com.fooddelivery.common.event.OrderCancelled;
import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.event.OrderItemPayload;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.security.JwtProperties;
import com.fooddelivery.common.test.PostgresKafkaTestBase;
import com.fooddelivery.common.test.TestTokens;
import com.fooddelivery.menu.persistence.MenuItemRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/** menu-service на настоящих PostgreSQL и Kafka. order-service изображаем сами, отправляя его события. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MenuFlowIntegrationTest extends PostgresKafkaTestBase {

    // Из сида: владелец owner@food.local и его ресторан Burger House (id 1, позиции 1..3)
    private static final UUID SEED_OWNER = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtProperties jwtProperties;

    @Autowired
    KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    MenuItemRepository menuItems;

    private HttpHeaders auth(UUID userId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(TestTokens.issue(jwtProperties, userId, role));
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Test
    void seedMenuIsVisibleToCustomer() {
        ResponseEntity<List> response = rest.exchange("/api/v1/restaurants/1/menu", HttpMethod.GET,
                new HttpEntity<>(auth(UUID.randomUUID(), CurrentUser.CUSTOMER)), List.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSizeGreaterThanOrEqualTo(3); // другие тесты могут добавить позиции
    }

    @Test
    void otherOwnerCannotAddItemsToSeedRestaurant() {
        String body = "{\"name\": \"Hack\", \"price\": 1.00, \"stock\": 1, \"available\": true}";
        ResponseEntity<String> foreign = rest.exchange("/api/v1/restaurants/1/menu", HttpMethod.POST,
                new HttpEntity<>(body, auth(UUID.randomUUID(), CurrentUser.RESTAURANT_OWNER)), String.class);
        assertThat(foreign.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<String> own = rest.exchange("/api/v1/restaurants/1/menu", HttpMethod.POST,
                new HttpEntity<>(body, auth(SEED_OWNER, CurrentUser.RESTAURANT_OWNER)), String.class);
        assertThat(own.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(own.getHeaders().getLocation()).isNotNull();
    }

    @Test
    void sagaReserveThenCompensate() {
        UUID orderId = UUID.randomUUID();
        int stockBefore = menuItems.findById(2L).orElseThrow().getStock(); // Fries

        // order-service создал заказ: 3 порции картошки по 2.50
        kafkaTemplate.send(Topics.ORDER_EVENTS, orderId.toString(), OrderCreated.of(orderId, "corr-it",
                UUID.randomUUID(), 1L, new BigDecimal("7.50"),
                List.of(new OrderItemPayload(2L, 3, new BigDecimal("2.50")))));

        // menu ответил StockReserved с владельцем ресторана
        try (Consumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                "bootstrap.servers", kafka.getBootstrapServers(),
                "group.id", "test-stock-events",
                "auto.offset.reset", "earliest",
                "key.deserializer", StringDeserializer.class,
                "value.deserializer", StringDeserializer.class))) {
            consumer.subscribe(List.of(Topics.STOCK_EVENTS));
            ConsumerRecord<String, String> reply = KafkaTestUtils.getSingleRecord(consumer, Topics.STOCK_EVENTS,
                    Duration.ofSeconds(20));
            assertThat(reply.key()).isEqualTo(orderId.toString());
            assertThat(reply.value()).contains("StockReserved").contains(SEED_OWNER.toString());
        }
        assertThat(menuItems.findById(2L).orElseThrow().getStock()).isEqualTo(stockBefore - 3);

        // Заказ отменили → товар вернулся на склад
        kafkaTemplate.send(Topics.ORDER_EVENTS, orderId.toString(),
                OrderCancelled.of(orderId, "corr-it", "Cancelled by customer"));
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(menuItems.findById(2L).orElseThrow().getStock()).isEqualTo(stockBefore));
    }
}
