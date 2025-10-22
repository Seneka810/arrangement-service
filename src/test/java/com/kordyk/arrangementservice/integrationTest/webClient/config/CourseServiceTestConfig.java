package com.kordyk.arrangementservice.integrationTest.webClient.config;

import com.kordyk.arrangementservice.common.webclient.WebClientCourseService;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@TestConfiguration
@EnableConfigurationProperties(AppPropertiesConfig.class)
public class CourseServiceTestConfig {
    @Bean
    WebClient courseServiceWebClient(AppPropertiesConfig props) {
        return WebClient.builder()
                .baseUrl(props.courseServiceUrl().contextPath())
                .build();
    }

    @Bean
    WebClientCourseService webClientCourseService(WebClient courseServiceWebClient,
                                                  AppPropertiesConfig props) {
        return new WebClientCourseService(courseServiceWebClient, props);
    }
}
