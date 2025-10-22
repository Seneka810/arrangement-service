package com.kordyk.arrangementservice.integrationTest.kafka;

import com.kordyk.arrangementservice.common.event.handler.MemberAddEventHandler;
import com.kordyk.arrangementservice.common.event.handler.NotificationEventHandler;
import com.kordyk.arrangementservice.common.event.model.MemberAddEvent;
import com.kordyk.arrangementservice.domain.group.repository.GroupRepository;
import com.kordyk.arrangementservice.domain.member.repository.MemberRepository;
import com.kordyk.arrangementservice.domain.member.service.MemberService;
import com.kordyk.arrangementservice.domain.schedule.repository.ScheduleRepository;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SpringBootTest(classes = {KafkaTestConfig.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KafkaIT extends BaseKafkaIT {
    private static final String TOPIC = "test-arrangement-topic";

    static {
        KAFKA.start();
    }

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private NotificationEventHandler notificationEventHandler;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private MemberAddEventHandler handler;

    @MockitoBean
    private MemberService memberService;

    @Autowired(required = false)
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void shouldProduceAndConsumeMessage() throws Exception {

        // Produce a message
        String key = "key";
        String value = "message";
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        kafkaTemplate = new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));

        kafkaTemplate.send(TOPIC, key, value).get(); // wait for send

        // Create a test consumer and verify receipt
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                KAFKA.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group");
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);

        DefaultKafkaConsumerFactory<String, String> cf =
                new DefaultKafkaConsumerFactory<>(consumerProps);

        try (var consumer = cf.createConsumer()) {
            consumer.subscribe(Collections.singletonList(TOPIC));
            ConsumerRecords<String, String> records =
                    consumer.poll(Duration.ofSeconds(10));
            Assertions.assertFalse(records.isEmpty(),
                    "Expected to receive at least one record");

            boolean matched = false;
            for (ConsumerRecord<String, String> rec : records) {
                if (key.equals(rec.key()) && value.equals(rec.value())) {
                    matched = true;
                    break;
                }
            }
            Assertions.assertTrue(matched,
                    "Did not find the expected key/value record in the topic");
        }
    }

    @Test
    @Transactional
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void notificationEventHandlerShouldPublishNotificationEvent() throws Exception {
        TestData.createGroupWithMemberAndScheduleForToday(
                groupRepository, memberRepository, scheduleRepository, "First Name", "Last Name"
        );

        // Act: invoke the handler
        notificationEventHandler.notifyMembersOfScheduledMeets();

        // Assert: consume from Kafka and verify at least one record exists
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                KAFKA.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "notification-handler-test-group");
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                ByteArrayDeserializer.class);

        DefaultKafkaConsumerFactory<String, byte[]> cf =
                new DefaultKafkaConsumerFactory<>(consumerProps);

        try (var consumer = cf.createConsumer()) {
            consumer.subscribe(Collections.singletonList(TOPIC));

            // Poll with simple retries to allow async send to complete
            ConsumerRecords<String, byte[]> records = ConsumerRecords.empty();
            for (int i = 0; i < 3 && records.isEmpty(); i++) {
                records = consumer.poll(Duration.ofSeconds(5));
            }

            Assertions.assertFalse(records.isEmpty(),
                    "Expected NotificationEventHandler to produce at least one record");
        }

    }

    @Test
    void shouldConsumeMemberAddEventAndInvokeService() throws Exception {
        // Start only the specific listener for this test (auto-start is globally disabled)
        var container = kafkaListenerEndpointRegistry.getListenerContainer("memberAddListener");
        Assertions.assertNotNull(container, "memberAddListener container not found");
        container.start();
        // Give the container a brief moment to subscribe and get assignments
        Thread.sleep(1000);


        // Arrange an event
        UUID memberId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        MemberAddEvent event = new MemberAddEvent(memberId, groupId);

        // Act: send the event to the topic the listener subscribes to
        kafkaTemplate.send("member-add-events-topic", memberId.toString(), event).get();

        // Assert: verify the handler invoked the service (async -> use timeout)
        Mockito.verify(memberService, Mockito.timeout(10_000))
                .addMember(memberId, groupId);

        container.stop();
    }
}
