package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class DatabaseHealthIndicator extends AbstractHealthIndicator {

    private final AppPropertiesConfig appPropertiesConfig;
    private final DataSource dataSource;

    public DatabaseHealthIndicator(
            final AppPropertiesConfig appPropertiesConfig,
            final DataSource dataSource) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.appPropertiesConfig = appPropertiesConfig;
        this.dataSource = dataSource;
    }

    @Override
    protected Health doHealthCheck() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(appPropertiesConfig.health().db()
                    .validationTimeoutSeconds())) {
                return Health.up()
                        .withDetail(
                                appPropertiesConfig.health().db().nameLabel(),
                                appPropertiesConfig.health().db()
                                        .statusSuccess()).build();
            }
            return Health.down()
                    .withDetail(appPropertiesConfig.health().db().nameLabel(),
                            appPropertiesConfig.health().db().statusUnknown())
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail(appPropertiesConfig.health().db().nameLabel(),
                            appPropertiesConfig.health().db().statusError())
                    .withException(e)
                    .build();
        }
    }
}

