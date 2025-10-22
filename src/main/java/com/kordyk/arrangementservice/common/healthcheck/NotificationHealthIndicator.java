package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.atomic.AtomicReference;

@Component
public class NotificationHealthIndicator extends AbstractHealthIndicator {

    private final WebClient webClientNotificationService;

    protected NotificationHealthIndicator(
            final AppPropertiesConfig appPropertiesConfig,
            @Qualifier("notificationServiceWebClient")
            final WebClient webClientNotificationService) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.webClientNotificationService = webClientNotificationService;
    }

    @Override
    protected Health doHealthCheck() {
        return getWebclientServiceHealthMetrics(webClientNotificationService);
    }
}
