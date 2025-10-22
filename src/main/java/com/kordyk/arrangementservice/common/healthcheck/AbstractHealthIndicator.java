package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.actuate.health.Health;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public abstract class AbstractHealthIndicator {
    private static final String DEFAULT_HTTP_STATUS_NAME = "httpStatus";
    private static final String DEFAULT_RESPONSE_TIME_NAME = "responseTimeMs";
    private final AtomicReference<Health> cache;
    private final AppPropertiesConfig appPropertiesConfig;

    protected AbstractHealthIndicator(
            final AtomicReference<Health> cache,
            final AppPropertiesConfig appPropertiesConfig) {
        this.cache = cache;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    protected abstract Health doHealthCheck();

    /**
     * Setter to allow a scheduler to update the cached health
     * without embedding refresh logic here.
     */

    public void setCachedHealth(final Health health) {
        cache.set(health);
    }

    /**
     * Computes current health details without mutating internal state.
     * Intended for external schedulers to orchestrate cache updates.
     */
    public final Health getHealthStatus() {
        Health baseStructure = doHealthCheck();
        return generateHealthDetails(baseStructure);
    }


    /**
     * Returns the cached or computed wrapped Health for internal aggregation.
     * A concrete aggregator implements HealthIndicator.health().
     */
    public Health componentHealth() {
        Health currentHealth = cache.get();
        if (currentHealth == null) {
            Health baseStructure = doHealthCheck();
            currentHealth = generateHealthDetails(baseStructure);
            cache.compareAndSet(null, currentHealth);
        }
        return currentHealth;
    }

    protected Map<String, Object> getOverallHealthMetrics() {
        return Collections.emptyMap();
    }

    protected Health getWebclientServiceHealthMetrics(
            final WebClient webClient) {
        long start = System.nanoTime();
        long nanosecondInterval = Long.parseLong(appPropertiesConfig
                .service().nanosecondsPerMillisecond());
        try {
            HttpStatusCode status = webClient.get()
                    .uri(appPropertiesConfig.health().webclientHealthUrl())
                    .exchangeToMono(response ->
                            Mono.just(response.statusCode()))
                    .block();

            long responseTime =
                    (System.nanoTime() - start) / nanosecondInterval;
            if (status != null && status.is2xxSuccessful()) {
                return Health.up()
                        .withDetail(
                                safeLabel(appPropertiesConfig.health()
                                                .httpStatusLabel(),
                                        DEFAULT_HTTP_STATUS_NAME),
                                status.value())
                        .withDetail(
                                safeLabel(appPropertiesConfig.health()
                                                .responseTimeLabel(),
                                        DEFAULT_RESPONSE_TIME_NAME),
                                responseTime)
                        .build();
            } else {
                int statusValue = (status != null)
                        ? status.value()
                        : HttpStatus.SERVICE_UNAVAILABLE.value();
                return Health.down()
                        .withDetail(
                                safeLabel(appPropertiesConfig.health()
                                                .httpStatusLabel(),
                                        DEFAULT_HTTP_STATUS_NAME),
                                statusValue)
                        .withDetail(
                                safeLabel(appPropertiesConfig.health()
                                                .responseTimeLabel(),
                                        DEFAULT_RESPONSE_TIME_NAME),
                                responseTime)
                        .build();
            }
        } catch (Exception e) {
            long responseTime = (System.nanoTime() - start)
                                / nanosecondInterval;
            return Health.down(e).withDetail(
                            safeLabel(appPropertiesConfig.health()
                                            .httpStatusLabel(),
                                    DEFAULT_HTTP_STATUS_NAME),
                            HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .withDetail(
                            safeLabel(appPropertiesConfig.health()
                                            .responseTimeLabel(),
                                    DEFAULT_RESPONSE_TIME_NAME),
                            responseTime)
                    .build();
        }

    }

    private Health generateHealthDetails(final Health baseStructure) {
        String currentUtcTime = getCurrentUtcTime();
        String componentName = getComponentName();

        Map<String, Object> components =
                assembleHealthComponentDetails(
                        baseStructure, currentUtcTime, componentName);

        Map<String, Object> statusDetails =
                assembleStatusDetails(
                        baseStructure, currentUtcTime, components);

        // Final structure
        return Health.status(baseStructure.getStatus())
                .withDetail(safeLabel(appPropertiesConfig.health().nameLabel(),
                                "serviceName"),
                        appPropertiesConfig.service().name())
                .withDetail(
                        safeLabel(appPropertiesConfig.health().versionLabel(),
                                "version"),
                        appPropertiesConfig.service().version())
                .withDetail(
                        safeLabel(appPropertiesConfig.health().buildTimeLabel(),
                                "buildTime"),
                        appPropertiesConfig.service().buildTime())
                .withDetail(safeLabel(
                                appPropertiesConfig.health()
                                        .statusDetailsLabel(),
                                "statusDetails"),
                        statusDetails)
                .build();
    }


    private Map<String, Object> assembleStatusDetails(
            final Health baseStructure,
            final String currentUtcTime,
            final Map<String, Object> components) {
        Map<String, Object> statusDetails = new HashMap<>();
        statusDetails.put(appPropertiesConfig.health().statusLabel(),
                baseStructure.getStatus().getCode());
        statusDetails.put(appPropertiesConfig.health().checkedLabel(),
                currentUtcTime);
        statusDetails.put(appPropertiesConfig.health().componentsLabel(),
                components);
        return statusDetails;
    }

    private Map<String, Object> assembleHealthComponentDetails(
            final Health baseStructure,
            final String currentUtcTime,
            final String componentName) {
        Map<String, Object> components = getOverallHealthMetrics();
        if (components.isEmpty()) {
            Map<String, Object> componentDetails =
                    new HashMap<>(baseStructure.getDetails());

            Map<String, Object> componentEntry = new HashMap<>();
            componentEntry.put(appPropertiesConfig.health().statusLabel(),
                    baseStructure.getStatus().getCode());
            componentEntry.put(appPropertiesConfig.health().checkedLabel(),
                    currentUtcTime);
            componentEntry.put(appPropertiesConfig.health().detailsLabel(),
                    componentDetails);

            components = new HashMap<>();
            components.put(componentName, componentEntry);
        }
        return components;
    }


    private String getComponentName() {
        String className = getClass().getSimpleName();
        if (className.endsWith("HealthIndicator")) {
            return className.substring(0, className.length()
                                          - "HealthIndicator".length());
        }
        return className;
    }

    private String getCurrentUtcTime() {
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());
    }

    /**
     * Ensures we never pass a null/blank key to Health.withDetail.
     */
    protected String safeLabel(final String key, final String defaultKey) {
        return (key == null || key.isBlank()) ? defaultKey : key;
    }

}
