package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.atomic.AtomicReference;

@Component
public class UserProfileServiceHealthIndicator
        extends AbstractHealthIndicator {

    private final WebClient userProfileServiceWebClient;

    public UserProfileServiceHealthIndicator(
            final AppPropertiesConfig appPropertiesConfig,
            @Qualifier("userProfileWebClient")
            final WebClient userProfileServiceWebClient) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.userProfileServiceWebClient = userProfileServiceWebClient;
    }

    @Override
    protected Health doHealthCheck() {
        return getWebclientServiceHealthMetrics(
                userProfileServiceWebClient);
    }
}

