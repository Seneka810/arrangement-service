package iprody.arrangementservice.domain.group.dto;

import iprody.arrangementservice.common.validator.BodyValidators;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record GroupRequestDto(
        @NotNull(groups = {
                BodyValidators.OnCreate.class,
                BodyValidators.OnUpdate.class})
        @Size(min = 3, max = 32)
        String name,
        @NotNull(groups = {
                BodyValidators.OnCreate.class,
                BodyValidators.OnUpdate.class})
        LocalDateTime scheduledFor) {

}
