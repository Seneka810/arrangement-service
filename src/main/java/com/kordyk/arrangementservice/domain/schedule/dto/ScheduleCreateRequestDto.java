package com.kordyk.arrangementservice.domain.schedule.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ScheduleCreateRequestDto(
        @NotNull
        UUID groupId,
        @NotNull
        @Size(min = 2, max = 4)
        String timezoneIdentifier) {
}
