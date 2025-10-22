package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.concurrent.atomic.AtomicReference;

@Component
public class CourseServiceHealthIndicator
        extends AbstractHealthIndicator {

    private final WebClient courseServiceWebClient;

    public CourseServiceHealthIndicator(
            final AppPropertiesConfig appPropertiesConfig,
            @Qualifier("courseServiceWebClient")
            final WebClient courseServiceWebClient) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.courseServiceWebClient = courseServiceWebClient;
    }

    @Override
    protected Health doHealthCheck() {
        return getWebclientServiceHealthMetrics(
                courseServiceWebClient);
    }
}

