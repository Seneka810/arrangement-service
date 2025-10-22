package com.kordyk.arrangementservice.integrationTest.webClient.config;

import com.kordyk.arrangementservice.common.webclient.WebClientNotificationServiceImpl;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@TestConfiguration
@EnableConfigurationProperties(AppPropertiesConfig.class)
public class NotificationServiceTestConfig {

    @Bean
    WebClient notificationServiceWebClient(AppPropertiesConfig props) {
        return WebClient.builder()
                .baseUrl(props.notificationServiceUrl().contextPath())
                .build();
    }

    @Bean
    WebClientNotificationServiceImpl webClientNotificationService(
            WebClient notificationServiceWebClient,
            AppPropertiesConfig props) {
        return new WebClientNotificationServiceImpl(
                notificationServiceWebClient, props);
    }
}
