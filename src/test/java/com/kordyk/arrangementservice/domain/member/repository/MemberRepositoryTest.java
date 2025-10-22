package com.kordyk.arrangementservice.domain.member.repository;

import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.group.repository.GroupRepository;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.liquibase.enabled=false")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private GroupRepository groupRepository;

    private Member savedMember;

    @BeforeEach
    void setUp() {
        Group group = new Group();
        group.setName("Group A");
        group.setScheduledFor(LocalDateTime.now().plusDays(1));
        group.setCreatedAt(LocalDateTime.now());
        groupRepository.save(group);

        Member member = new Member();
        member.setId(UUID.randomUUID());
        member.setFirstName("John");
        member.setLastName("Doe");
        member.setAvatar("avatar.png");
        member.setActive(true);
        member.setGroup(group);
        savedMember = memberRepository.save(member);
    }

    @AfterEach
    void tearDown() {
        memberRepository.deleteAll();
        groupRepository.deleteAll();
    }

    @Test
    void shouldFindMemberById() {
        memberRepository.inactivateMember(savedMember.getId());

        Member member =
                memberRepository.findById(savedMember.getId()).orElseThrow();
        assertThat(member).isNotNull();
        assertThat(member.getActive()).isTrue();
    }

    @Test
    void shouldInactivateMember() {
        Member member =
                memberRepository.findById(savedMember.getId()).orElseThrow();
        member.setActive(false);
        memberRepository.save(member);

        Member updatedMember = memberRepository.findById(savedMember.getId()).orElseThrow();
        assertThat(updatedMember).isNotNull();
        assertThat(updatedMember.getActive()).isFalse();
    }
}