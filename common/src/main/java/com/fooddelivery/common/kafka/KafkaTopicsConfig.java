// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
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

/**
 * Общая Kafka-конфигурация order и menu. Подключается через @Import(KafkaTopicsConfig.class).
 *
 * 1) Топики: KafkaAdmin создаёт их при старте. 3 партиции; ключ сообщения = orderId,
 *    поэтому все события одного заказа идут в одну партицию и читаются по порядку.
 * 2) Обработка ошибок консьюмера: 2 повтора с паузой 1 с, потом сообщение уходит в <топик>.DLT
 *    в ту же партицию, и консьюмер идёт дальше (одно "ядовитое" сообщение не блокирует очередь).
 *    Spring Boot сам ставит этот бин (CommonErrorHandler) во все @KafkaListener.
 */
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

    // У DLT столько же партиций: сообщение из партиции N кладём в партицию N топика .DLT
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
