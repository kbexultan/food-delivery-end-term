package com.fooddelivery.common.test;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.kafka.KafkaContainer;

public abstract class PostgresKafkaTestBase extends PostgresTestBase {

    @Container
    @ServiceConnection
    protected static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.8.0");
}
