package com.kordyk.arrangementservice.domain.schedule.common;

import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleCreateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleResponseDto;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING
)
public interface ScheduleMapper {
    ScheduleResponseDto toDto(Schedule schedule);
    Schedule toEntity(ScheduleCreateRequestDto scheduleResponseDto);
}
