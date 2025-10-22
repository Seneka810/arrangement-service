package com.kordyk.arrangementservice.domain.member.dto.notification;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record NotificationSettingsDto(
        @NotEmpty
        @Valid
        List<NotificationChannelDto> channels,
        @NotNull
        List<TopicSettingsDto> topics
) {
}
