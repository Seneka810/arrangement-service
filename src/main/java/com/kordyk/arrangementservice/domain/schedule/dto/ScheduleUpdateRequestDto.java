package com.kordyk.arrangementservice.domain.schedule.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ScheduleUpdateRequestDto(
        @NotNull
        @Size(min = 2, max = 4)
        String timezoneIdentifier
) {
}
