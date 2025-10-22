package com.kordyk.arrangementservice.domain.group.common;

import com.kordyk.arrangementservice.common.filter.FilterSpecification;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.member.entity.UserRole;
import jakarta.persistence.criteria.Join;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class GroupSpecifications implements FilterSpecification<Group> {
    private final AppPropertiesConfig appPropertiesConfig;

    public GroupSpecifications(final AppPropertiesConfig appPropertiesConfig) {
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    public Specification<Group> filterByName(final String groupName) {
        return (root, query, builder) -> builder.like(
                root.get(appPropertiesConfig.groupLabel().name()),
                "%" + groupName + "%");
    }

    @Override
    public Specification<Group> filterByStartDateTo(
            final LocalDateTime startDateTo) {
        return (root, query, builder) -> builder.lessThan(
                root.get(appPropertiesConfig.groupLabel().startDate()),
                startDateTo);
    }

    @Override
    public Specification<Group> filterByStartDateFrom(
            final LocalDateTime startDateFrom) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(
                root.get(appPropertiesConfig.groupLabel().startDate()),
                startDateFrom);
    }

    @Override
    public Specification<Group> filterByDateRange(
            final LocalDateTime startDateTo,
            final LocalDateTime startDateFrom) {
        return (root, query, builder) -> builder.between(
                root.get(appPropertiesConfig.groupLabel().startDate()),
                startDateFrom, startDateTo);
    }

    @Override
    public Specification<Group> filterByMembers(
            final List<UUID> memberIds) {
        return (root, query, builder) -> root.get(
                        appPropertiesConfig.groupLabel().members())
                .get(appPropertiesConfig.groupLabel().memberId()).in(memberIds);
    }

    @Override
    public Specification<Group> filterByMentorRole(
            final String mentorRoleName) {
        return (root, query, builder) -> {
            Join<Group, Member> membersJoin =
                    root.join(appPropertiesConfig.groupLabel().members());
            Join<Member, UserRole> rolesJoin =
                    membersJoin.join(
                            appPropertiesConfig.groupLabel().memberRoles());
            return builder.equal(rolesJoin, mentorRoleName);
        };
    }

    @Override
    public Pageable validatePageable(final Pageable pageable) {
        int pageSize = pageable.getPageSize();
        int pageNumber = pageable.getPageNumber();

        if (pageSize != appPropertiesConfig.pageSize().ten()
            && pageSize != appPropertiesConfig.pageSize().twentyFive()
            && pageSize != appPropertiesConfig.pageSize().fifty()) {
            pageSize = appPropertiesConfig.pageSize().ten();
        }

        if (!pageable.getSort().isSorted()) {
            return PageRequest.of(pageNumber, pageSize,
                    Sort.by(appPropertiesConfig.groupLabel().startDate()));
        }

        return PageRequest.of(pageNumber, pageSize, pageable.getSort());
    }
}
