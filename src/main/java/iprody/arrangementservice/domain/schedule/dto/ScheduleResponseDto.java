package iprody.arrangementservice.domain.schedule.dto;

import java.util.UUID;

public record ScheduleResponseDto(
        UUID id,
        String timezoneIdentifier
) {
}
