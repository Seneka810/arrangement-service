package com.kordyk.arrangementservice.integrationTest.kafka;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.kafka.ConfluentKafkaContainer;

abstract class BaseKafkaIT {
    static final String DEFAULT_TOPIC = "test-arrangement-topic";

    @Container
    protected static final ConfluentKafkaContainer KAFKA =
            new ConfluentKafkaContainer("confluentinc/cp-kafka:7.6.1");

    @DynamicPropertySource
    static void registerKafkaProps(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.kafka.consumer.auto-offset-reset", () -> "earliest");
        registry.add("spring.kafka.listener.auto-startup", () -> "false");
        registry.add("spring.kafka.consumer.group-id", () -> "test-it-group");
        registry.add("spring.kafka.producer.key-serializer",
                () -> "org.apache.kafka.common.serialization.StringSerializer");
        registry.add("spring.kafka.producer.value-serializer",
                () -> "org.springframework.kafka.support.serializer.JsonSerializer");
        registry.add("spring.kafka.producer.properties.spring.json.trusted.packages",
                () -> "*");
        registry.add("spring.kafka.consumer.value-deserializer",
                () -> "org.springframework.kafka.support.serializer.JsonDeserializer");
        registry.add("spring.kafka.consumer.properties.spring.json.trusted.packages",
                () -> "*");
        registry.add("spring.kafka.consumer.properties.spring.json.use.type.headers",
                () -> "true");
        registry.add("app.kafka-producer.notification-topic", () -> DEFAULT_TOPIC);
        registry.add("spring.task.scheduling.enabled", () -> "false");
    }

    protected String bootstrapServers() {
        return KAFKA.getBootstrapServers();
    }

}
