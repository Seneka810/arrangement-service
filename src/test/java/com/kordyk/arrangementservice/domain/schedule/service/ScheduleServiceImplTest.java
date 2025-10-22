package com.kordyk.arrangementservice.domain.schedule.service;

import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.group.service.GroupService;
import com.kordyk.arrangementservice.domain.meet.service.MeetService;
import com.kordyk.arrangementservice.domain.schedule.common.ScheduleMapper;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleCreateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;
import com.kordyk.arrangementservice.domain.schedule.repository.ScheduleRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScheduleServiceImplTest {

    @InjectMocks
    private ScheduleServiceImpl scheduleService;

    @Mock
    private GroupService groupService;

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private MeetService meetService;

    @Mock
    private ScheduleMapper scheduleMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() {
        Mockito.reset(groupService);
        Mockito.reset(scheduleRepository);
    }

    @Test
    void getScheduleById_ShouldReturnSchedule_WhenScheduleExists() {
        UUID scheduleId = UUID.randomUUID();
        Schedule expectedSchedule = new Schedule();
        expectedSchedule.setId(scheduleId);
        expectedSchedule.setTimezoneIdentifier("UTC");

        Mockito.when(scheduleRepository.findById(scheduleId))
                .thenReturn(Optional.of(expectedSchedule));

        Schedule result = scheduleService.getScheduleById(scheduleId);

        assertEquals(expectedSchedule, result);
        assertEquals("UTC", result.getTimezoneIdentifier());
    }

    @Test
    void getScheduleById_ShouldThrowException_WhenScheduleDoesNotExist() {
        UUID scheduleId = UUID.randomUUID();

        Mockito.when(scheduleRepository.findById(scheduleId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> scheduleService.getScheduleById(scheduleId));
    }

    @Test
    void setSchedule_ShouldSaveSchedule_WhenValidGroup() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        ScheduleCreateRequestDto
                schedule = new ScheduleCreateRequestDto(groupId, "UTC");
        Schedule mappedSchedule = new Schedule();
        mappedSchedule.setTimezoneIdentifier("UTC");

        Mockito.when(groupService.getGroup(groupId))
                .thenReturn(group);
        Mockito.when(scheduleMapper.toEntity(schedule)).thenReturn(mappedSchedule);
        Mockito.when(scheduleRepository.save(mappedSchedule))
                .thenReturn(mappedSchedule);
        Mockito.when(meetService.saveMeet(Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Schedule result = scheduleService.setSchedule(schedule);

        assertEquals("UTC", result.getTimezoneIdentifier());
        assertEquals(group, result.getGroup());
        Mockito.verify(scheduleRepository).save(mappedSchedule);
    }

    @Test
    void setSchedule_ShouldThrowException_WhenGroupDoesNotExist() {
        UUID groupId = UUID.randomUUID();
        ScheduleCreateRequestDto
                schedule = new ScheduleCreateRequestDto(groupId, "UTC");

        Mockito.when(groupService.getGroup(groupId))
                .thenThrow(new RuntimeException("Group not found"));

        assertThrows(RuntimeException.class,
                () -> scheduleService.setSchedule(schedule));
        Mockito.verifyNoInteractions(scheduleRepository);
    }
}