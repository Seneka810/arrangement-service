package com.kordyk.arrangementservice.domain.schedule.service;

import com.kordyk.arrangementservice.common.exception.NotFoundException;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.group.service.GroupService;
import com.kordyk.arrangementservice.domain.meet.entity.Meet;
import com.kordyk.arrangementservice.domain.meet.service.MeetService;
import com.kordyk.arrangementservice.domain.schedule.common.ScheduleMapper;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleCreateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleUpdateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;
import com.kordyk.arrangementservice.domain.schedule.repository.ScheduleRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ScheduleServiceImpl implements ScheduleService {
    private final ScheduleRepository scheduleRepository;
    private final GroupService groupService;
    private final MeetService meetService;
    private final ScheduleMapper scheduleMapper;
    private final AppPropertiesConfig appPropertiesConfig;

    public ScheduleServiceImpl(final ScheduleRepository scheduleRepository,
                               final GroupService groupService,
                               final MeetService meetService,
                               final ScheduleMapper scheduleMapper,
                               final AppPropertiesConfig appPropertiesConfig) {
        this.scheduleRepository = scheduleRepository;
        this.groupService = groupService;
        this.meetService = meetService;
        this.scheduleMapper = scheduleMapper;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    @Transactional
    public Schedule setSchedule(final ScheduleCreateRequestDto schedule) {
        Group group = groupService.getGroup(schedule.groupId());
        if (group.getSchedule() != null) {
            throw new IllegalStateException(
                    appPropertiesConfig.exception().scheduleAlreadyAssigned());
        }
        Schedule createdSchedule = scheduleMapper.toEntity(schedule);
        createdSchedule.setGroup(group);
        group.setSchedule(createdSchedule);

        Meet meet = scheduleMeeting(group.getScheduledFor());
        createdSchedule.addMeet(meet);

        return scheduleRepository.save(createdSchedule);
    }

    @Override
    public Schedule getScheduleById(final UUID scheduleId) {
        return scheduleRepository.findById(scheduleId).orElseThrow(() ->
                new NotFoundException(scheduleId,
                        appPropertiesConfig.exception().scheduleNotFound()));
    }

    @Override
    @Transactional
    public Schedule updateSchedule(
            final UUID id, final ScheduleUpdateRequestDto schedule) {
        Schedule foundSchedule =
                scheduleRepository.findById(id).orElseThrow(() ->
                        new NotFoundException(id,
                                appPropertiesConfig.exception()
                                        .scheduleNotFound()));
        BeanUtils.copyProperties(schedule, foundSchedule);
        return scheduleRepository.save(foundSchedule);
    }

    @Override
    public List<Schedule> getSchedulesByGroupIds(final List<UUID> groupIds) {
        return scheduleRepository.findByGroupIds(groupIds);
    }

    private Meet scheduleMeeting(final LocalDateTime groupScheduledFor) {
        Meet meet = new Meet();
        meet.setProperties(groupScheduledFor);
        return meetService.saveMeet(meet);
    }
}
