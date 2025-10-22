package com.kordyk.arrangementservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppPropertiesConfig(
        PageSizeConfig pageSize,
        GroupLabelConfig groupLabel,
        CourseServiceUrlConfig courseServiceUrl,
        UserProfileServiceUrlConfig userProfileServiceUrl,
        ExceptionConfig exception,
        ServiceConfig service,
        TraceIdConfig traceId,
        JwtConfig jwt,
        HealthConfig health,
        NotificationServiceUrlConfig notificationServiceUrl,
        KafkaProducerConfig kafkaProducer
) {
    public record PageSizeConfig(int ten, int twentyFive, int fifty) {
    }

    public record GroupLabelConfig(String startDate, String name,
                                   String members, String memberRoles,
                                   String memberId) {
    }

    public record CourseServiceUrlConfig(String contextPath,
                                         String fetchCourses) {

    }

    public record UserProfileServiceUrlConfig(String contextPath,
                                              String fetchUser,
                                              String fetchUsersList) {
    }

    public record NotificationServiceUrlConfig(String contextPath,
                                               String sendNotification) {
    }

    public record ExceptionConfig(String groupNotFound,
                                  String memberNotFound,
                                  String scheduleNotFound,
                                  String coursesNotFound,
                                  String scheduleAlreadyAssigned,
                                  String notificationServiceError) {

    }

    public record ServiceConfig(String name,
                                String label,
                                String version,
                                String buildTime,
                                String nanosecondsPerMillisecond) {

    }

    public record TraceIdConfig(String header, String label) {

    }

    public record JwtConfig(String rolesLabel, String resourceAccessLabel) {

    }

    public record HealthConfig(String httpStatusLabel,
                               String responseTimeLabel,
                               String statusLabel,
                               String checkedLabel,
                               String componentsLabel,
                               String detailsLabel,
                               String statusDetailsLabel,
                               String nameLabel,
                               String buildTimeLabel,
                               String versionLabel,
                               String componentsMergedCountLabel,
                               String webclientHealthUrl,
                               DatabaseConfig db,
                               KafkaConfig kafka,
                               CertConfig cert) {

    }

    public record DatabaseConfig(String nameLabel,
                                 String statusSuccess,
                                 String statusUnknown,
                                 String statusError,
                                 Integer validationTimeoutSeconds) {

    }

    public record KafkaConfig(String bootstrapServers,
                              Integer timeoutMs,
                              String clusterIdLabel,
                              String nodesLabel,
                              String bootstrapServersLabel) {

    }

    public record CertConfig(String keyStoreLocation,
                             String keyStorePassword,
                             String keyStoreType) {

    }

    public record KafkaProducerConfig(String notificationTopic) {
    }
}
