package com.kordyk.arrangementservice.integrationTest.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafka;

@TestConfiguration
@EnableKafka
public class KafkaTestConfig {
    @Bean
    NewTopic arrangementTopic() {
        return new NewTopic(BaseKafkaIT.DEFAULT_TOPIC, 1, (short) 1);
    }

    @Bean
    NewTopic memberAddEventsTopic() {
        return new NewTopic("member-add-events-topic", 1, (short) 1);
    }

}
