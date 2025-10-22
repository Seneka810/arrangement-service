package com.kordyk.arrangementservice.api;

import com.kordyk.arrangementservice.domain.schedule.common.ScheduleMapper;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleCreateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleResponseDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleUpdateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;
import com.kordyk.arrangementservice.domain.schedule.service.ScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class ScheduleController implements ScheduleApi {
    private final ScheduleService scheduleService;
    private final ScheduleMapper scheduleMapper;

    public ScheduleController(final ScheduleService scheduleService,
                              final ScheduleMapper scheduleMapper) {
        this.scheduleService = scheduleService;
        this.scheduleMapper = scheduleMapper;
    }

    @Override
    public ResponseEntity<ScheduleResponseDto> setScheduleForGroup(
           final ScheduleCreateRequestDto schedule) {
        Schedule groupSchedule =
                scheduleService.setSchedule(schedule);
        return new ResponseEntity<>(scheduleMapper.toDto(groupSchedule),
                HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<ScheduleResponseDto> updateScheduleForGroup(
            final UUID id,
            final ScheduleUpdateRequestDto schedule) {
        Schedule groupSchedule = scheduleService.updateSchedule(id, schedule);
        return new ResponseEntity<>(scheduleMapper.toDto(groupSchedule),
                HttpStatus.OK);
    }
}
