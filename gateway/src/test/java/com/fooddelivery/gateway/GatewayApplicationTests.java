package com.fooddelivery.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // JWT-ключ и CORS origin для тестов (src/test/resources/application-test.yaml)
class GatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
