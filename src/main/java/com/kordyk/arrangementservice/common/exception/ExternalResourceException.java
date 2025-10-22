package com.kordyk.arrangementservice.common.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ExternalResourceException extends RuntimeException {
    private final UUID resourceId;

    public ExternalResourceException(final UUID resourceId,
                                     final String message) {
        super(message);
        this.resourceId = resourceId;
    }
}
