package com.kordyk.arrangementservice.common.event.handler;

import com.kordyk.arrangementservice.common.event.model.NotificationRequestedEvent;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.group.service.GroupService;
import com.kordyk.arrangementservice.domain.meet.entity.Meet;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.member.service.MemberService;
import com.kordyk.arrangementservice.domain.schedule.entity.Schedule;
import com.kordyk.arrangementservice.domain.schedule.service.ScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@Component
public class NotificationEventHandler {
    private final KafkaTemplate<String, NotificationRequestedEvent>
            kafkaTemplate;
    private final AppPropertiesConfig appPropertiesConfig;
    private final GroupService groupService;
    private final MemberService memberService;
    private final ScheduleService scheduleService;

    public NotificationEventHandler(
            final KafkaTemplate<String, NotificationRequestedEvent>
                    kafkaTemplate,
            final AppPropertiesConfig appPropertiesConfig,
            final GroupService groupService,
            final MemberService memberService,
            final ScheduleService scheduleService) {
        this.kafkaTemplate = kafkaTemplate;
        this.appPropertiesConfig = appPropertiesConfig;
        this.groupService = groupService;
        this.memberService = memberService;
        this.scheduleService = scheduleService;
    }

    @Transactional(readOnly = true)
    public void notifyMembersOfScheduledMeets()
            throws ExecutionException, InterruptedException {
        LocalDate today = LocalDate.now(ZoneId.of("UTC"));

        GroupMemberIds groupMemberIds = getGroupMemberIdsForToday(today);

        List<Meet> scheduledMeets = getScheduledMeets(groupMemberIds);

        if (scheduledMeets.isEmpty() || groupMemberIds.memberIds().isEmpty()) {
            log.info(
                    "No scheduled meets or members found for {}, "
                    + "skipping notification.", today);
            return;
        }

        sendNotification(scheduledMeets, groupMemberIds.memberIds());
    }

    private List<Meet> getScheduledMeets(final GroupMemberIds groupMemberIds) {
        List<Schedule> schedules =
                scheduleService.getSchedulesByGroupIds(
                        groupMemberIds.groupIds());
        return schedules.stream().map(Schedule::getMeets).flatMap(Set::stream)
                .toList();
    }

    private GroupMemberIds getGroupMemberIdsForToday(final LocalDate today) {
        List<Group> groups = groupService.getScheduledGroups(today);
        List<UUID> groupIds = groups.stream().map(Group::getId).toList();
        List<Member> members = memberService.getMembersByGroupIds(groupIds);
        List<UUID> memberIds = members.stream().map(Member::getId).toList();

        return new GroupMemberIds(groupIds, memberIds);
    }

    private void sendNotification(final List<Meet> scheduledMeets,
                                  final List<UUID> memberIds)
            throws InterruptedException, ExecutionException {
        ProducerRecord<String, NotificationRequestedEvent> notificationRecord =
                createNotification(scheduledMeets, memberIds);

        SendResult<String, NotificationRequestedEvent> notificationSendResult =
                kafkaTemplate.send(notificationRecord).get();

        log.info("Today's events sent to Kafka Broker: {}",
                notificationSendResult);
    }

    private ProducerRecord<String, NotificationRequestedEvent>
    createNotification(
            final List<Meet> scheduledMeets,
            final List<UUID> memberIds) {
        List<NotificationRequestedEvent.Event> notificationEvents =
                scheduledMeets.stream()
                        .map(meet -> new NotificationRequestedEvent.Event(
                                meet.getScheduledFor().toInstant(
                                        ZoneOffset.UTC),
                                String.format("Meet %s scheduled for today",
                                        meet),
                                NotificationRequestedEvent.Topic.SIGNIFICANT))
                        .toList();

        NotificationRequestedEvent notificationEvent =
                new NotificationRequestedEvent(memberIds, notificationEvents);

        String notificationKey =
                createNotificationId(scheduledMeets, memberIds);

        return new ProducerRecord<>(
                appPropertiesConfig.kafkaProducer().notificationTopic(),
                notificationKey,
                notificationEvent
        );
    }

    private String createNotificationId(final List<Meet> meets,
                                        final List<UUID> memberIds) {
        LocalDate day = LocalDate.now(ZoneId.of("UTC"));
        String meetIdsStr = meets.stream()
                .map(Meet::getId)
                .filter(Objects::nonNull)
                .sorted()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        String memberIdsStr = memberIds.stream()
                .filter(Objects::nonNull)
                .sorted()
                .map(UUID::toString)
                .collect(Collectors.joining(","));

        String notificationBaseString =
                day + "|" + meetIdsStr + "|" + memberIdsStr;
        return UUID.nameUUIDFromBytes(notificationBaseString
                .getBytes(StandardCharsets.UTF_8)).toString();
    }

    private record GroupMemberIds(List<UUID> groupIds, List<UUID> memberIds) {
    }
}
