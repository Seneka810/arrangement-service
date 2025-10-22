package com.kordyk.arrangementservice.common.event.handler;

import com.kordyk.arrangementservice.common.event.model.MemberAddEvent;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.member.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@KafkaListener(id = "memberAddListener", topics = "member-add-events-topic")
public class MemberAddEventHandler {

    private final MemberService memberService;

    public MemberAddEventHandler(final MemberService memberService) {
        this.memberService = memberService;
    }

    @KafkaHandler
    public void handleAddMember(@Payload final MemberAddEvent memberAddEvent,
                                @Headers final Map<String, Object> headers) {

        try {
            Member member = memberService.addMember(memberAddEvent.memberId(),
                    memberAddEvent.groupId());
            log.info("Member {} added to group with id: {}",
                    member, memberAddEvent.groupId());
        } catch (DataIntegrityViolationException e) {
            log.error("Failed to add member {} to group with id: {}",
                    memberAddEvent.memberId(), memberAddEvent.groupId());
            throw new DataIntegrityViolationException(e.getMessage());
        }
    }
}
