package com.kordyk.arrangementservice.common.logging;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    private final AppPropertiesConfig appPropertiesConfig;

    public LoggingAspect(final AppPropertiesConfig appPropertiesConfig) {
        this.appPropertiesConfig = appPropertiesConfig;
    }


    @Around("""
                execution(* iprody.arrangementservice.api..*(..)) ||
                execution(* iprody.arrangementservice.domain..*(..))
            """)
    public Object logService(final ProceedingJoinPoint joinPoint)
            throws Throwable {
        String methodName = joinPoint.getSignature().getName();

        // Log entering the method
        log.info("Entering method {} with parameters {}",
                methodName, joinPoint.getArgs());

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Exception exception) {
            log.error("Exception in method {}: {}",
                    methodName, exception.getMessage());
            throw exception;
        }

        // Log exiting the method
        if (result != null) {
            log.info(
              "Exiting method {} with return value {}", methodName, result);
        } else {
            log.info(
              "Exiting method {} with no return value", methodName);
        }

        return result;
    }

    @Around("""
            @annotation(org.springframework.kafka.annotation.KafkaHandler) ||
            @annotation(org.springframework.kafka.annotation.KafkaListener)
            """)
    public Object logKafkaHandlers(
            final ProceedingJoinPoint joinPoint) throws Throwable {
        String traceMdcKey = appPropertiesConfig.traceId().label();
        String currentTraceId = MDC.get(traceMdcKey);
        if (currentTraceId == null || currentTraceId.isBlank()) {
            String traceId = extractTraceId(joinPoint.getArgs());
            MDC.put(traceMdcKey, traceId);
        }

        try {
            return joinPoint.proceed();
        } finally {
            MDC.remove(traceMdcKey);
        }
    }

    private String extractTraceId(final Object[] args) {
        for (Object arg : args) {
            String traceId = extractTraceIdFromArg(arg);
            if (isNotBlank(traceId)) {
                return traceId;
            }
        }
        return UUID.randomUUID().toString();
    }

    private String extractTraceIdFromArg(final Object arg) {
        String traceHeaderName = appPropertiesConfig.traceId().header();
        if (arg instanceof Map<?, ?> map) {
            Object traceIdValue = map.get(traceHeaderName);
            String traceId = headerValueToString(traceIdValue);
            if (isNotBlank(traceId)) {
                return traceId;
            }
            return null;
        }

        if (arg instanceof Message<?> message) {
            MessageHeaderAccessor accessor =
                    MessageHeaderAccessor.getAccessor(
                            message,
                            MessageHeaderAccessor.class
                    );
            if (accessor != null) {
                Object traceIdValue = accessor.getHeader(traceHeaderName);
                String traceId = headerValueToString(traceIdValue);
                if (isNotBlank(traceId)) {
                    return traceId;
                }
            }

            Object rawKafkaCorrelation =
                    message.getHeaders().get(KafkaHeaders.CORRELATION_ID);
            String kafkaCorrelation = headerValueToString(rawKafkaCorrelation);
            if (isNotBlank(kafkaCorrelation)) {
                return kafkaCorrelation;
            }
            return null;
        }

        return null;
    }

    private boolean isNotBlank(final String text) {
        return text != null && !text.isBlank();
    }

    private String headerValueToString(final Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        return raw.toString();
    }

}

