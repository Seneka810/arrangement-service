package com.kordyk.arrangementservice.integrationTest.webClient;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.common.webclient.WebClientUserProfileService;
import com.kordyk.arrangementservice.integrationTest.webClient.config.UserProfileServiceTestConfig;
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

import java.util.List;
import java.util.UUID;

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = UserProfileServiceTestConfig.class)
class WebClientUserProfileServiceIT extends BaseWebclientIT {

    @DynamicPropertySource
    static void mockServerProps(DynamicPropertyRegistry registry) {
        registry.add("app.user-profile-service-url.context-path",
                () -> "http://localhost:" + port + "/api/lms/user-profile-service");
        registry.add("app.user-profile-service-url.fetch-users-list", () -> "/users/list");
        registry.add("app.user-profile-service-url.fetch-user", () -> "/users/{id}");
    }

    @Autowired
    private WebClientUserProfileService service;

    @Test
    void fetchById_shouldReturnMono_ofUser_on200() {
        String id = UUID.randomUUID().toString();
        client.when(
                request()
                        .withMethod("GET")
                        .withPath("/api/lms/user-profile-service/users/" + id)
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("{}")
        );

        StepVerifier.create(service.fetchById(id))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void fetchById_shouldError_withExternalResourceException_on5xx() {
        String id = UUID.randomUUID().toString();
        client.when(
                request()
                        .withMethod("GET")
                        .withPath("/api/lms/user-profile-service/users/" + id)
        ).respond(
                response()
                        .withStatusCode(502)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("{\"message\":\"bad gateway\"}")
        );

        StepVerifier.create(service.fetchById(id))
                .expectErrorSatisfies(ex -> Assertions.assertInstanceOf(
                        ExternalResourceException.class, ex))
                .verify();
    }

    @Test
    void fetchListByIds_shouldReturnFlux_ofUsers_on200() {
        List<String> ids = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString());

        client.when(
                request()
                        .withMethod("GET")
                        .withPath("/api/lms/user-profile-service/users/list")
                        .withQueryStringParameter("ids", String.join(",", ids))
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("[{}, {}]")
        );

        StepVerifier.create(service.fetchListByIds(ids))
                .expectNextCount(2)
                .verifyComplete();
    }

}
