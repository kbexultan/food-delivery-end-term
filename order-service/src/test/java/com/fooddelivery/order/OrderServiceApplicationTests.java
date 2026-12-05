package com.fooddelivery.order;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Needs Postgres + Kafka; replaced by a Testcontainers integration test later.
@Disabled("requires Postgres and Kafka")
@SpringBootTest
class OrderServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
