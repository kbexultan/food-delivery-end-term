package com.fooddelivery.common.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** Declares topics; Spring's KafkaAdmin creates them at startup. Services pull it in with @Import. */
@Configuration(proxyBeanMethods = false)
public class KafkaTopicsConfig {

    @Bean
    NewTopic orderEventsTopic() {
        return TopicBuilder.name(Topics.ORDER_EVENTS).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic stockEventsTopic() {
        return TopicBuilder.name(Topics.STOCK_EVENTS).partitions(3).replicas(1).build();
    }
}
