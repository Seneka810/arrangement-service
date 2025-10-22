package com.kordyk.arrangementservice.common.healthcheck;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class KafkaHealthIndicator extends AbstractHealthIndicator {

    private final AppPropertiesConfig appPropertiesConfig;

    public KafkaHealthIndicator(
            final AppPropertiesConfig appPropertiesConfig) {
        super(new AtomicReference<>(), appPropertiesConfig);
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    protected Health doHealthCheck() {
        try (Admin admin = Admin.create(Map.of(
                AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                appPropertiesConfig.health().kafka().bootstrapServers()
        ))) {
            DescribeClusterResult result = admin.describeCluster();
            String clusterId = result.clusterId()
                    .get(Duration.ofMillis(
                             appPropertiesConfig.health().kafka().timeoutMs())
                            .toMillis(), TimeUnit.MILLISECONDS);
            int nodes = result.nodes()
                    .get(Duration.ofMillis(
                            appPropertiesConfig.health().kafka().timeoutMs())
                            .toMillis(), TimeUnit.MILLISECONDS).size();
            return Health.up()
                    .withDetail(appPropertiesConfig.health().kafka()
                            .clusterIdLabel(), clusterId)
                    .withDetail(
                            appPropertiesConfig.health().kafka().nodesLabel(),
                            nodes)
                    .withDetail(appPropertiesConfig.health().kafka()
                                    .bootstrapServersLabel(),
                            appPropertiesConfig.health().kafka()
                                    .bootstrapServers())
                    .build();
        } catch (Exception ex) {
            Thread.currentThread().interrupt();
            return Health.down(ex)
                    .withDetail(appPropertiesConfig.health().kafka()
                                    .bootstrapServersLabel(),
                            appPropertiesConfig.health().kafka()
                                    .bootstrapServers())
                    .build();
        }
    }
}


