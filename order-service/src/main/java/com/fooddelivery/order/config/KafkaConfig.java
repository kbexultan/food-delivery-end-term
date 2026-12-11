// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9).
package com.fooddelivery.order.config;

import com.fooddelivery.common.kafka.KafkaTopicsConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(KafkaTopicsConfig.class)
public class KafkaConfig {
}
