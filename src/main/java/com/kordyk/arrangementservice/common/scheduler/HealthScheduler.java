package com.kordyk.arrangementservice.common.scheduler;

import com.kordyk.arrangementservice.common.healthcheck.AbstractHealthIndicator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HealthScheduler {
    private final List<AbstractHealthIndicator> indicators;

    public HealthScheduler(final List<AbstractHealthIndicator> indicators) {
        this.indicators = indicators;
    }

    @Scheduled(fixedRateString = "${app.health.poll-interval-ms}")
    public void refreshAll() {
        for (AbstractHealthIndicator indicator : indicators) {
            indicator.setCachedHealth(indicator.getHealthStatus());
        }
    }

}
