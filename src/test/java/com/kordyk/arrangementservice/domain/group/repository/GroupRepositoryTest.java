package com.kordyk.arrangementservice.domain.group.repository;

import com.kordyk.arrangementservice.domain.classlesson.entity.ClassLesson;
import com.kordyk.arrangementservice.domain.classlesson.repository.ClassLessonRepository;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.member.repository.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest(properties = "spring.liquibase.enabled=false")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GroupRepositoryTest {

    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private ClassLessonRepository classLessonRepository;

    @BeforeEach
    void setUp() {
        ClassLesson lesson = new ClassLesson();
        lesson.setSummary("Lesson Summary");
        lesson.setDescription("Lesson Description");
        lesson.setHomework("Homework Details");
        lesson.setGroups(new HashSet<>());
        classLessonRepository.save(lesson);

        Group group = new Group();
        group.setName("Group A");
        group.setScheduledFor(LocalDateTime.now().plusDays(1));
        group.setCreatedAt(LocalDateTime.now());
        group.setMembers(new HashSet<>());
        groupRepository.save(group);

        Member member = new Member();
        member.setId(UUID.randomUUID());
        member.setFirstName("John");
        member.setLastName("Doe");
        member.setAvatar("avatar.png");
        member.setActive(true);
        member.setGroup(group);

        memberRepository.save(member);

        group.addMember(member);
        group.addLesson(lesson);
        groupRepository.save(group);
    }

    @AfterEach
    void tearDown() {
        memberRepository.deleteAll();
        classLessonRepository.deleteAll();
        groupRepository.deleteAll();
    }

    @Test
    void testFindGroupList_withValidSpecificationAndPageable_shouldReturnPagedResults() {
        Specification<Group> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.equal(
                        root.get("name"), "Group A");
        PageRequest pageRequest = PageRequest.of(0, 10);

        Page<Group> result =
                groupRepository.findAll(spec, pageRequest);

        assertEquals(1, result.getTotalElements());
        assertEquals("Group A", result.getContent().get(0).getName());
        assertEquals("John", result.getContent().get(0).getMembers().stream().findFirst().get().getFirstName());
        assertEquals("Lesson Summary",
                result.getContent().get(0).getLessons().stream().findFirst().get().getSummary());
    }
}