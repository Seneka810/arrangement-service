package com.kordyk.arrangementservice.integrationTest.webClient;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.common.webclient.WebClientNotificationServiceImpl;
import com.kordyk.arrangementservice.domain.member.dto.UserProfileResponseDto;
import com.kordyk.arrangementservice.integrationTest.webClient.config.NotificationServiceTestConfig;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockserver.model.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = NotificationServiceTestConfig.class)
class WebClientNotificationServiceImplIT extends BaseWebclientIT {

    @DynamicPropertySource
    static void mockServerProps(DynamicPropertyRegistry registry) {
        registry.add("app.notification-service-url.context-path",
                () -> "http://localhost:" + port + "/api/lms/notification-service");
        registry.add("app.notification-service-url.send-notification", () -> "/notifications");
    }

    @Autowired
    private WebClientNotificationServiceImpl service;


    private UserProfileResponseDto sampleUser() {
        String memberId = UUID.randomUUID().toString();
        return new UserProfileResponseDto(
                memberId,
                "First Name",
                "Last Name",
                "first.last@test.com",
                null,
                true,
                null
        );
    }

    @Test
    void sendNotification_shouldComplete_on2xx() {
        client.when(
                request()
                        .withMethod("POST")
                        .withPath("/api/lms/notification-service/notifications")
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("{}")
        );

        StepVerifier.create(service.sendNotification(sampleUser()))
                .verifyComplete();

        client.verify(
                request()
                        .withMethod("POST")
                        .withPath("/api/lms/notification-service/notifications")
        );
    }

    @Test
    void sendNotification_shouldError_withExternalResourceException_on5xx() {
        client.when(
                request()
                        .withMethod("POST")
                        .withPath("/api/lms/notification-service/notifications")
        ).respond(
                response()
                        .withStatusCode(502)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("{\"message\":\"bad gateway\"}")
        );

        StepVerifier.create(service.sendNotification(sampleUser()))
                .expectErrorSatisfies(ex -> Assertions.assertInstanceOf(
                        ExternalResourceException.class, ex))
                .verify();
    }

}
