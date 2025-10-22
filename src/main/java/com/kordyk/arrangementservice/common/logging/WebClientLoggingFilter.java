package com.kordyk.arrangementservice.common.logging;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

@Slf4j
public final class WebClientLoggingFilter {
    private WebClientLoggingFilter() {
        throw new IllegalArgumentException("Utility class is not creatable");
    }

    public static ExchangeFilterFunction logRequestDetails() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            logRequest(request); // Logs the request details
            return Mono.just(request);
        });
    }

    public static ExchangeFilterFunction logResponseDetails(
            final String traceId, final String serviceName) {
        return ExchangeFilterFunction.ofResponseProcessor(response ->
            // Propagate the MDC context explicitly for reactive logging
                Mono.deferContextual(ctx -> {
                String traceIdValue = ctx.getOrDefault(traceId, "");
                String serviceNameValue = ctx.getOrDefault(serviceName, "");
                MDC.put(traceId, traceIdValue);
                MDC.put(serviceName, serviceNameValue);
                logResponse(
                        response); // Logs the response details with MDC values
                MDC.remove(traceId);
                MDC.remove(serviceName);
                return Mono.just(response);
        }));
    }

    private static void logRequest(final ClientRequest request) {
        if (log.isInfoEnabled()) {
            log.info("Sending Request: Method = {}, URL = {}, Headers = {}",
                    request.method(),
                    request.url(),
                    request.headers());
        } else if (log.isTraceEnabled()) {
            log.trace("Sending Request: "
                      + "Method = {}, URL = {}, Headers = {}, Payload = {}",
                    request.method(),
                    request.url(),
                    request.headers(),
                    request.body());
        }
    }

    private static void logResponse(final ClientResponse response) {
        log.info("Received Response: Status = {}", response.statusCode());
    }

}
