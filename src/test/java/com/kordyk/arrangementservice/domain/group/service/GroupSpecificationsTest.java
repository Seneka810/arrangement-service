package com.kordyk.arrangementservice.domain.group.service;

import com.kordyk.arrangementservice.common.filter.Filter;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.group.common.GroupSpecifications;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.member.entity.UserRole;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupSpecificationsTest {

    @Mock
    private AppPropertiesConfig appPropertiesConfig;

    @InjectMocks
    private GroupSpecifications groupSpecifications;

    private Root<Group> mockRoot;
    private CriteriaQuery<?> mockQuery;
    private CriteriaBuilder mockBuilder;

    @BeforeEach
    void setUp() {
        mockRoot = Mockito.mock(Root.class);
        mockQuery = Mockito.mock(CriteriaQuery.class);
        mockBuilder = Mockito.mock(CriteriaBuilder.class);
        when(appPropertiesConfig.groupLabel()).thenReturn(Mockito.mock(AppPropertiesConfig.GroupLabelConfig.class));
    }

    @AfterEach
    void tearDown() {
        Mockito.reset(mockRoot);
        Mockito.reset(mockQuery);
        Mockito.reset(mockBuilder);
    }

    @Test
    void testFilterByStartDateTo_WhenDateMatches_ShouldReturnSpecification() {
        // Arrange
        LocalDateTime dateFilter = LocalDateTime.now();

        // Stub
        when(mockRoot.get(appPropertiesConfig.groupLabel().name())).thenReturn(
                Mockito.mock(Path.class));
        when(mockBuilder.lessThan(Mockito.any(),
                Mockito.any(LocalDateTime.class))).thenReturn(
                Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByStartDateTo(dateFilter);

        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }

    @Test
    void testFilterByName_WhenNameMatches_ShouldReturnSpecification() {
        // Arrange
        String nameFilter = "testName";

        // Stub
        when(mockRoot.get(appPropertiesConfig.groupLabel().name())).thenReturn(
                Mockito.mock(Path.class));
        when(mockBuilder.like(Mockito.any(), anyString())).thenReturn(
                Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByName(nameFilter);

        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }

    @Test
    void testFilterByStartDateFrom_WhenDateMatches_ShouldReturnSpecification() {
        // Arrange
        LocalDateTime dateFilter = LocalDateTime.now();

        // Stub
        when(mockRoot.get(appPropertiesConfig.groupLabel().startDate())).thenReturn(
                Mockito.mock(Path.class));
        when(mockBuilder.greaterThanOrEqualTo(Mockito.any(),
                Mockito.any(LocalDateTime.class))).thenReturn(
                Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByStartDateFrom(dateFilter);

        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }

    @Test
    void testFilterByDateRange_WhenDatesMatch_ShouldReturnSpecification() {
        // Arrange
        LocalDateTime startDateTo = LocalDateTime.of(2025, 7, 1, 0, 0);
        LocalDateTime startDateFrom = LocalDateTime.of(2025, 7, 5, 0, 0);

        // Stub
        when(mockRoot.get(appPropertiesConfig.groupLabel().startDate())).thenReturn(
                Mockito.mock(Path.class));
        when(mockBuilder.between(Mockito.any(), eq(startDateFrom),
                eq(startDateTo))).thenReturn(
                Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByDateRange(startDateTo,
                        startDateFrom);

        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }


    @Test
    void testFilterByMembers_WhenMemberIdsMatch_ShouldReturnSpecification() {
        // Arrange
        List<UUID> memberIds = List.of(UUID.randomUUID(), UUID.randomUUID());

        // Stub
        Path<Object> mockPath = Mockito.mock(Path.class);
        when(mockRoot.get(appPropertiesConfig.groupLabel().members())).thenReturn(mockPath);
        when(mockPath.get(appPropertiesConfig.groupLabel().memberId())).thenReturn(mockPath);
        when(mockPath.in(memberIds)).thenReturn(Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByMembers(memberIds);
        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }

    @Test
    void testFilterByMembers_WhenMemberIdsEmpty_ShouldReturnSpecification() {
        // Arrange
        List<UUID> memberIds = List.of();

        // Stub
        Path<Object> mockPath = Mockito.mock(Path.class);
        when(mockRoot.get(appPropertiesConfig.groupLabel().members())).thenReturn(mockPath);
        when(mockPath.get(appPropertiesConfig.groupLabel().memberId())).thenReturn(mockPath);
        when(mockPath.in(memberIds)).thenReturn(Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByMembers(memberIds);
        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }

    @Test
    void testFilterByMentorRole_WhenRoleMatches_ShouldReturnSpecification() {
        // Arrange
        String mentorRoleName = "mentor";

        // Stub
        Join<Group, Member> mockMembersJoin = Mockito.mock(Join.class);
        Join<Member, UserRole> mockRolesJoin = Mockito.mock(Join.class);
        Predicate equalsPredicate = Mockito.mock(Predicate.class);

        // Stub
        Mockito.when(mockRoot.<Group, Member>join(appPropertiesConfig.groupLabel().members())).thenReturn(mockMembersJoin);
        Mockito.when(mockMembersJoin.<Member, UserRole>join(appPropertiesConfig.groupLabel().memberRoles())).thenReturn(mockRolesJoin);
        Mockito.when(mockBuilder.equal(Mockito.any(), anyString())).thenReturn(equalsPredicate);

        // Act
        Specification<Group> specification =
                groupSpecifications.filterByMentorRole(mentorRoleName);
        Predicate predicate =
                specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        assertNotNull(predicate);
    }


    @Test
    void testWithFilter_WhenAllFiltersApplied_ShouldReturnCombinedSpecification() {
        // Arrange
        Filter filter = Filter.builder()
                .groupName("Test Group")
                .startDateFrom(LocalDateTime.of(2025, 8, 1, 0, 0))
                .startDateTo(LocalDateTime.of(2025, 10, 1, 0, 0))
                .memberIds(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .mentor(UserRole.MENTOR.getRoleName())
                .build();

        // Stub and mocks
        Path<Object> mockPath = Mockito.mock(Path.class);
        when(mockRoot.get(appPropertiesConfig.groupLabel().members())).thenReturn(mockPath);
        when(mockPath.get(appPropertiesConfig.groupLabel().memberId())).thenReturn(mockPath);

        Join<Group, Member> mockMembersJoin = Mockito.mock(Join.class);
        Join<Member, UserRole> mockRolesJoin = Mockito.mock(Join.class);
        when(mockRoot.<Group, Member>join(appPropertiesConfig.groupLabel().members())).thenReturn(
                mockMembersJoin);
        when(mockMembersJoin.<Member, UserRole>join(
                appPropertiesConfig.groupLabel().memberRoles())).thenReturn(mockRolesJoin);
        when(mockPath.in(filter.getMemberIds())).thenReturn(
                Mockito.mock(Predicate.class));
        when(mockBuilder.equal(Mockito.any(), anyString())).thenReturn(
                Mockito.mock(Predicate.class));

        // Act
        Specification<Group> specification =
                groupSpecifications.withFilter(filter);
        specification.toPredicate(mockRoot, mockQuery, mockBuilder);

        // Assert
        Mockito.verify(mockRoot).join(appPropertiesConfig.groupLabel().members());
        Mockito.verify(mockMembersJoin).join(appPropertiesConfig.groupLabel().memberRoles());
        Mockito.verify(mockBuilder).equal(mockRolesJoin,
                UserRole.MENTOR.getRoleName());
        Mockito.verify(mockBuilder)
                .like(Mockito.any(), eq("%Test Group%"));
        Mockito.verify(mockBuilder)
                .between(Mockito.<Expression<LocalDateTime>>any(), eq(filter.getStartDateFrom()), eq(filter.getStartDateTo()));
        Mockito.verify(mockPath)
                .in(filter.getMemberIds());
    }
}