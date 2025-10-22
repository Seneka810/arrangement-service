package com.kordyk.arrangementservice.domain.group.dto;

import com.kordyk.arrangementservice.domain.classlesson.entity.ClassLesson;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record GroupResponseDto(
        UUID id,
        String name,
        LocalDateTime scheduledFor,
        Schedule schedule,
        Set<Member> members,
        Set<ClassLesson> lessons
) {
}
