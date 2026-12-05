package com.fooddelivery.order;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // JWT-ключ для тестов (src/test/resources/application-test.yaml)
class OrderServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
