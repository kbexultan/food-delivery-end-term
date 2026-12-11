// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.config;

import com.fooddelivery.common.kafka.KafkaTopicsConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** Топики, DLT и обработчик ошибок консьюмера — общие, из common. */
@Configuration(proxyBeanMethods = false)
@Import(KafkaTopicsConfig.class)
public class KafkaConfig {
}
