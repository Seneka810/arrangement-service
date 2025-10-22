package com.kordyk.arrangementservice.integrationTest.webClient.config;

import com.kordyk.arrangementservice.common.webclient.WebClientUserProfileService;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@TestConfiguration
@EnableConfigurationProperties(AppPropertiesConfig.class)
public class UserProfileServiceTestConfig {

    @Bean
    WebClient userProfileWebClient(AppPropertiesConfig props) {
        return WebClient.builder()
                .baseUrl(props.userProfileServiceUrl().contextPath())
                .build();
    }

    @Bean
    WebClientUserProfileService webClientUserProfileService(WebClient userProfileWebClient,
                                                            AppPropertiesConfig props) {
        return new WebClientUserProfileService(userProfileWebClient, props);
    }
}
