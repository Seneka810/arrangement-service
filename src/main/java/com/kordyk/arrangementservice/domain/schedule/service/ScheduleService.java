package com.kordyk.arrangementservice.domain.schedule.service;

import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleCreateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleUpdateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;

import java.util.List;
import java.util.UUID;

public interface ScheduleService {
    Schedule setSchedule(ScheduleCreateRequestDto schedule);

    Schedule getScheduleById(UUID scheduleId);

    Schedule updateSchedule(UUID id, ScheduleUpdateRequestDto schedule);

    List<Schedule> getSchedulesByGroupIds(List<UUID> groupIds);
}
