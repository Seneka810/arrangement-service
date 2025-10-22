package com.kordyk.arrangementservice.domain.member.service;

import com.kordyk.arrangementservice.domain.member.entity.Member;

import java.util.List;
import java.util.UUID;

public interface MemberService {

    Member addMember(UUID memberId, UUID groupId);

    void inactivateMember(UUID memberId);

    Member getMemberById(UUID memberId);

    List<Member> getMembersByGroupIds(List<UUID> groupIds);
}
