package com.kordyk.arrangementservice.common.exception;

import lombok.Getter;

import java.util.UUID;

@Getter
public class NotFoundException extends RuntimeException {
    private final UUID resourceId;

    public NotFoundException(final UUID resourceId, final String message) {
        super(message);
        this.resourceId = resourceId;
    }

}

