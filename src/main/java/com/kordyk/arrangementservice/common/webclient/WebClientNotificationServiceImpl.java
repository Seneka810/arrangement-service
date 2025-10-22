package com.kordyk.arrangementservice.common.webclient;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.member.dto.UserProfileResponseDto;
import com.kordyk.arrangementservice.domain.member.dto.notification.NotificationConfigDto;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class WebClientNotificationServiceImpl
        implements WebClientNotificationService {

    private final WebClient notificationServiceWebClient;
    private final AppPropertiesConfig appPropertiesConfig;

    public WebClientNotificationServiceImpl(
            final WebClient notificationServiceWebClient,
            final AppPropertiesConfig appPropertiesConfig) {
        this.notificationServiceWebClient = notificationServiceWebClient;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    public Mono<Void> sendNotification(
            final UserProfileResponseDto userProfile) {
        NotificationConfigDto notificationConfig =
                createNotificationConfig(userProfile);
        return notificationServiceWebClient
                .post()
                .uri(appPropertiesConfig.notificationServiceUrl()
                        .sendNotification())
                .bodyValue(notificationConfig)
                .retrieve()
                .toBodilessEntity()
                .then()
                .onErrorMap(e ->
                        new ExternalResourceException(null, e.getMessage()));


    }
}
