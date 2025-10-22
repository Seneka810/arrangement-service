package iprody.arrangementservice.domain.group.dto;

import iprody.arrangementservice.domain.classlesson.entity.ClassLesson;
import iprody.arrangementservice.domain.member.entity.Member;
import iprody.arrangementservice.domain.schedule.entity.Schedule;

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
