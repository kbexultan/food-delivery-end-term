// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.order;

import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.event.StockReserved;
import com.fooddelivery.common.kafka.Topics;
import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.security.JwtProperties;
import com.fooddelivery.common.test.PostgresKafkaTestBase;
import com.fooddelivery.common.test.TestTokens;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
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

/**
 * Весь сервис на настоящих PostgreSQL и Kafka (Testcontainers).
 * menu-service здесь нет — его ответ (StockReserved) отправляем в Kafka сами.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureObservability(tracing = false) // в тестах Spring Boot по умолчанию выключает /actuator/prometheus
class OrderFlowIntegrationTest extends PostgresKafkaTestBase {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtProperties jwtProperties;

    @Autowired
    KafkaTemplate<String, Object> kafkaTemplate;

    private HttpHeaders auth(UUID userId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(TestTokens.issue(jwtProperties, userId, role));
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> call(HttpMethod method, String url, String body, HttpHeaders headers,
                                     HttpStatus expected) {
        ResponseEntity<Map> response = rest.exchange(url, method, new HttpEntity<>(body, headers), Map.class);
        assertThat(response.getStatusCode()).isEqualTo(expected);
        return response.getBody();
    }

    @Test
    void sagaHappyPath_createReserveComplete() {
        UUID customerId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        String body = """
                {"restaurantId": 1, "items": [{"menuItemId": 1, "name": "Burger", "unitPrice": 5.00, "quantity": 2}]}
                """;

        // 1. Клиент создаёт заказ → PENDING
        Map<String, Object> created = call(HttpMethod.POST, "/api/v1/orders", body,
                auth(customerId, CurrentUser.CUSTOMER), HttpStatus.CREATED);
        String orderId = (String) created.get("id");
        assertThat(created.get("status")).isEqualTo("PENDING");

        // 2. В Kafka ушло OrderCreated с клиентом из JWT
        try (Consumer<String, String> consumer = stringConsumer("test-order-events")) {
            consumer.subscribe(java.util.List.of(Topics.ORDER_EVENTS));
            ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(consumer, Topics.ORDER_EVENTS,
                    Duration.ofSeconds(20));
            assertThat(record.key()).isEqualTo(orderId);
            assertThat(record.value()).contains(customerId.toString()).contains(OrderCreated.TYPE);
        }

        // 3. "menu-service" отвечает StockReserved → заказ CONFIRMED
        kafkaTemplate.send(Topics.STOCK_EVENTS, orderId,
                StockReserved.of(UUID.fromString(orderId), "test-correlation", ownerId));
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(call(HttpMethod.GET, "/api/v1/orders/" + orderId, null,
                        auth(customerId, CurrentUser.CUSTOMER), HttpStatus.OK).get("status")).isEqualTo("CONFIRMED"));

        // 4. Чужой владелец не видит заказ (404), свой — завершает
        call(HttpMethod.POST, "/api/v1/orders/" + orderId + "/complete", null,
                auth(UUID.randomUUID(), CurrentUser.RESTAURANT_OWNER), HttpStatus.NOT_FOUND);
        Map<String, Object> completed = call(HttpMethod.POST, "/api/v1/orders/" + orderId + "/complete", null,
                auth(ownerId, CurrentUser.RESTAURANT_OWNER), HttpStatus.OK);
        assertThat(completed.get("status")).isEqualTo("COMPLETED");

        // 5. Завершённый заказ отменить нельзя → 409
        call(HttpMethod.POST, "/api/v1/orders/" + orderId + "/cancel", null,
                auth(customerId, CurrentUser.CUSTOMER), HttpStatus.CONFLICT);
    }

    @Test
    void brokenMessageGoesToDeadLetterTopic() {
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(Map.of(
                "bootstrap.servers", kafka.getBootstrapServers(),
                "key.serializer", StringSerializer.class,
                "value.serializer", StringSerializer.class))) {
            producer.send(new ProducerRecord<>(Topics.STOCK_EVENTS, "broken-key", "this is not json"));
        }

        try (Consumer<String, String> consumer = stringConsumer("test-dlt")) {
            consumer.subscribe(java.util.List.of(Topics.STOCK_EVENTS_DLT));
            ConsumerRecord<String, String> dead = KafkaTestUtils.getSingleRecord(consumer, Topics.STOCK_EVENTS_DLT,
                    Duration.ofSeconds(30));
            assertThat(dead.key()).isEqualTo("broken-key");
        }
    }

    @Test
    void prometheusMetricsArePublic() {
        ResponseEntity<String> response = rest.getForEntity("/actuator/prometheus", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("orders_placed_total");
    }

    private Consumer<String, String> stringConsumer(String groupId) {
        return new KafkaConsumer<>(Map.of(
                "bootstrap.servers", kafka.getBootstrapServers(),
                "group.id", groupId,
                "auto.offset.reset", "earliest",
                "key.deserializer", StringDeserializer.class,
                "value.deserializer", StringDeserializer.class));
    }
}
