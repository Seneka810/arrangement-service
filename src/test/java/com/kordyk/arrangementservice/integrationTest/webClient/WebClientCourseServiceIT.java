package com.kordyk.arrangementservice.integrationTest.webClient;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.common.webclient.WebClientCourseService;
import com.kordyk.arrangementservice.integrationTest.webClient.config.CourseServiceTestConfig;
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

import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = CourseServiceTestConfig.class)
class WebClientCourseServiceIT extends BaseWebclientIT {

    @DynamicPropertySource
    static void mockServerProps(DynamicPropertyRegistry registry) {
        registry.add("app.course-service-url.context-path",
                () -> "http://localhost:" + port + "/api/lms/course-service");
        registry.add("app.course-service-url.fetch-courses", () -> "/courses");
    }

    @Autowired
    private WebClientCourseService service;

    @Test
    void fetchList_shouldReturnFluxOfCourses_on200Response() {
        client.when(
                request()
                        .withMethod("GET")
                        .withPath("/api/lms/course-service/courses")
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("[{}, {}]")
        );


        StepVerifier.create(service.fetchList())
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void fetchList_shouldErrorWithExternalResourceException_on5xxResponse() {
        client.when(
                request()
                        .withMethod("GET")
                        .withPath("/api/lms/course-service/courses")
        ).respond(
                response()
                        .withStatusCode(502)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody("{\"message\":\"bad gateway\"}")
        );

        StepVerifier.create(service.fetchList())
                .expectErrorSatisfies(ex -> Assertions.assertInstanceOf(
                        ExternalResourceException.class, ex))
                .verify();
    }

}
