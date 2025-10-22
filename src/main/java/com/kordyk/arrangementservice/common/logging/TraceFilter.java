package com.kordyk.arrangementservice.common.logging;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceFilter extends OncePerRequestFilter {
    private final AppPropertiesConfig appPropertiesConfig;

    public TraceFilter(final AppPropertiesConfig appPropertiesConfig) {
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    protected void doFilterInternal(
            @NonNull final HttpServletRequest request,
            @NonNull final HttpServletResponse response,
            @NonNull final FilterChain filterChain)
            throws ServletException, IOException {
        // Get traceId from the request header, or generate a new one if missing
        String traceId =
                request.getHeader(appPropertiesConfig.traceId().header());
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString();
        }
        MDC.put(appPropertiesConfig.traceId().label(), traceId);
        MDC.put(appPropertiesConfig.service().label(),
                appPropertiesConfig.service().name());

        try {
            // Add the traceId to the response header
            response.setHeader(appPropertiesConfig.traceId().header(), traceId);

            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(appPropertiesConfig.traceId().label());
            MDC.remove(appPropertiesConfig.service().label());
        }

    }
}
