package iprody.arrangementservice.common.healthcheck;

import iprody.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.actuate.health.Status;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class ArrangementServiceHealthIndicator
        extends AbstractHealthIndicator implements HealthIndicator {

    private final AppPropertiesConfig appPropertiesConfig;
    private final List<AbstractHealthIndicator> healthComponents;
    private Map<String, Object> mergedHealthComponents = Map.of();

    public ArrangementServiceHealthIndicator(
            final AppPropertiesConfig appPropertiesConfig,
            final AppPropertiesConfig appPropertiesConfig1,
            final List<AbstractHealthIndicator> healthComponents) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.appPropertiesConfig = appPropertiesConfig1;
        this.healthComponents = healthComponents;
    }

    @Override
    public Health health() {
        return componentHealth();
    }

    @Override
    protected Health doHealthCheck() {
        Map<String, Object> components = new LinkedHashMap<>();
        boolean isHealthy = true;

        for (AbstractHealthIndicator healthCheckService : healthComponents) {
            if (healthCheckService == this) {
                continue;
            }
            Health currentHealth = healthCheckService.componentHealth();
            Map<String, Object> componentHealthInfo =
                    getHealthComponentDetails(currentHealth);
            components.putAll(componentHealthInfo);

            isHealthy = checkComponentHealth(componentHealthInfo, isHealthy);
        }

        mergedHealthComponents = components;
        Status currentStatus = isHealthy ? Status.UP : Status.DOWN;

        return Health.status(currentStatus)
                .withDetail(
                        appPropertiesConfig.health()
                                .componentsMergedCountLabel(),
                        components.size())
                .build();
    }

    @Override
    protected Map<String, Object> getOverallHealthMetrics() {
        return mergedHealthComponents;
    }

    private Map<String, Object> getHealthComponentDetails(
            final Health currentHealth) {
        Object statusDetails = currentHealth.getDetails()
                .get(appPropertiesConfig.health().statusDetailsLabel());
        if (!(statusDetails instanceof Map<?, ?> sdMap)) {
            return Map.of();
        }
        Object componentDetails =
                sdMap.get(appPropertiesConfig.health().componentsLabel());
        if (!(componentDetails instanceof Map<?, ?> healthData)) {
            return Map.of();
        }
        Map<String, Object> healthDetails = new LinkedHashMap<>();
        for (Map.Entry<?, ?> healthMetric : healthData.entrySet()) {
            healthDetails.put(String.valueOf(
                            healthMetric.getKey()),
                    healthMetric.getValue());
        }
        return healthDetails;
    }

    private boolean isComponentUp(final Object componentStatus) {
        if (!(componentStatus instanceof Map<?, ?> statusDetails)) {
            return false;
        }
        Object componentStatusValue = statusDetails
                .get(appPropertiesConfig.health().statusLabel());
        return componentStatusValue != null
               && "UP".equals(String.valueOf(componentStatusValue));
    }

    private boolean checkComponentHealth(
            final Map<String, Object> componentHealthInfo,
            final boolean isHealthy) {
        return isHealthy
               && !componentHealthInfo.isEmpty()
               && componentHealthInfo.values().stream()
                       .allMatch(this::isComponentUp);

    }

}

