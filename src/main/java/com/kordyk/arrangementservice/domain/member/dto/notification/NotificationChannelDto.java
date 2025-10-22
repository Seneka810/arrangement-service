package com.kordyk.arrangementservice.domain.member.dto.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationChannelDto(
        @NotNull
        ChannelName name,
        @NotBlank
        String address,
        @NotNull
        Boolean enabled
) {
    public enum ChannelName {
        EMAIL,
        TELEGRAM
    }
}
