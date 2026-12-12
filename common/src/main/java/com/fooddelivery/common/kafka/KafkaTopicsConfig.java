package com.fooddelivery.common.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration(proxyBeanMethods = false)
public class KafkaTopicsConfig {

    private static final int PARTITIONS = 3;

    @Bean
    NewTopic orderEventsTopic() {
        return TopicBuilder.name(Topics.ORDER_EVENTS).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic stockEventsTopic() {
        return TopicBuilder.name(Topics.STOCK_EVENTS).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic orderEventsDltTopic() {
        return TopicBuilder.name(Topics.ORDER_EVENTS_DLT).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic stockEventsDltTopic() {
        return TopicBuilder.name(Topics.STOCK_EVENTS_DLT).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer toDlt = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, exception) -> new TopicPartition(record.topic() + Topics.DLT_SUFFIX, record.partition()));
        return new DefaultErrorHandler(toDlt, new FixedBackOff(1000L, 2));
    }
}
