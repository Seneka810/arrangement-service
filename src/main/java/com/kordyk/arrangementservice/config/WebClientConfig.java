package com.kordyk.arrangementservice.config;

import com.kordyk.arrangementservice.common.logging.WebClientLoggingFilter;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.context.Context;

@Configuration
public class WebClientConfig {
    private final AppPropertiesConfig appPropertiesConfig;

    public WebClientConfig(final AppPropertiesConfig appPropertiesConfig) {
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Bean
    public WebClient courseServiceWebClient() {
        return createWebClient(
                appPropertiesConfig.courseServiceUrl().contextPath());
    }

    @Bean
    public WebClient userProfileWebClient() {
        return createWebClient(
                appPropertiesConfig.userProfileServiceUrl().contextPath());
    }

    @Bean
    public WebClient notificationServiceWebClient() {
        return createWebClient(
                appPropertiesConfig.notificationServiceUrl().contextPath());
    }

    private WebClient createWebClient(final String baseUrl) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .filter((request, next) -> {
                    String traceId = MDC.get(
                            appPropertiesConfig.traceId().label());
                    ClientRequest.Builder builder = ClientRequest.from(request);
                    if (traceId != null && !traceId.isBlank()) {
                        builder.header(appPropertiesConfig.traceId().header(),
                                traceId);
                    }
                    ClientRequest newRequest = builder.build();
                    return next.exchange(newRequest);
                })
                .filter((request, next) -> next.exchange(request)
                        .contextWrite(ctx -> {
                            String traceId =
                                    MDC.get(appPropertiesConfig.traceId()
                                            .label());
                            String serviceName =
                                    MDC.get(appPropertiesConfig.service()
                                            .label());
                            return updateContextWithTraceInfo(
                                    ctx, traceId, serviceName);
                        }))
                .filter(WebClientLoggingFilter.logRequestDetails())
                .filter(WebClientLoggingFilter.logResponseDetails(
                        appPropertiesConfig.traceId().label(),
                        appPropertiesConfig.service().label()))
                .build();
    }

    private Context updateContextWithTraceInfo(final Context ctx,
                                               final String traceId,
                                               final String serviceName) {
        Context updated = ctx;
        if (traceId != null && !traceId.isBlank()) {
            updated = updated.put(
                    appPropertiesConfig.traceId().label(),
                    traceId);
        }
        if (serviceName != null && !serviceName.isBlank()) {
            updated = updated.put(
                    appPropertiesConfig.service().label(),
                    serviceName);
        }
        return updated;
    }

}
