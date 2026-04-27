package com.inventory.config;


import com.fitness.kafka.KafkaListenerContainerFactoryBuilder;
import com.fitness.kafka.KafkaProperties;
import com.inventory.event.order.OrderCompensatedEvent;
import com.inventory.event.order.OrderCreatedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;


@Configuration
public class KafkaConfig {

    private final KafkaListenerContainerFactoryBuilder listenerFactoryBuilder;
    private final KafkaProperties kafkaProperties;

    public KafkaConfig(KafkaListenerContainerFactoryBuilder listenerFactoryBuilder, KafkaProperties kafkaProperties) {
        this.listenerFactoryBuilder = listenerFactoryBuilder;
        this.kafkaProperties = kafkaProperties;
    }

    @Bean
    public InventoryOutboxTopicResolver inventoryOutboxTopicResolver() {
        return new InventoryOutboxTopicResolver(kafkaProperties);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderCreatedEvent> orderCreatedKafkaListenerContainerFactory() {
        return listenerFactoryBuilder.json(OrderCreatedEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderCompensatedEvent> orderCompensatedKafkaListenerContainerFactory() {
        return listenerFactoryBuilder.json(OrderCompensatedEvent.class);
    }
}
