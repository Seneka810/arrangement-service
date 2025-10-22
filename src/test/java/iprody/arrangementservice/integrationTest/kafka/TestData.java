package iprody.arrangementservice.integrationTest.kafka;

import iprody.arrangementservice.domain.group.entity.Group;
import iprody.arrangementservice.domain.group.repository.GroupRepository;
import iprody.arrangementservice.domain.meet.entity.Meet;
import iprody.arrangementservice.domain.member.entity.Member;
import iprody.arrangementservice.domain.member.repository.MemberRepository;
import iprody.arrangementservice.domain.schedule.entity.Schedule;
import iprody.arrangementservice.domain.schedule.repository.ScheduleRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.UUID;

public class TestData {

    private TestData() {
    }

    static void createGroupWithMemberAndScheduleForToday(
            GroupRepository groupRepository,
            MemberRepository memberRepository,
            ScheduleRepository scheduleRepository,
            String memberFirstName,
            String memberLastName
    ) {
        ZoneId utc = ZoneId.of("UTC");
        LocalDateTime nowUtc = LocalDateTime.now(utc);

        Group group = new Group();
        group.setName("it-group");
        group.setCreatedAt(nowUtc.minusDays(1));
        group.setScheduledFor(nowUtc);
        group.setMembers(new HashSet<>());
        group = groupRepository.saveAndFlush(group);

        Member member = new Member();
        member.setId(UUID.randomUUID());
        member.setFirstName(memberFirstName);
        member.setLastName(memberLastName);
        member.setAvatar("avatar.png");
        member.setActive(true);
        member.setGroup(group);
        member = memberRepository.saveAndFlush(member);

        group.getMembers().add(member);
        groupRepository.saveAndFlush(group);

        Schedule schedule = new Schedule();
        schedule.setGroup(group);
        schedule.setTimezoneIdentifier("UTC");

        Meet meet = new Meet();
        meet.setProperties(nowUtc);
        schedule.addMeet(meet);

        scheduleRepository.saveAndFlush(schedule);
    }

}
