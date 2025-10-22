package com.kordyk.arrangementservice.common.filter;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface FilterSpecification<T> {

    Specification<T> filterByName(String name);

    Specification<T> filterByStartDateTo(LocalDateTime startDateTo);

    Specification<T> filterByStartDateFrom(LocalDateTime startDateFrom);

    Specification<T> filterByDateRange(LocalDateTime startDateTo,
                                       LocalDateTime startDateFrom);

    Specification<T> filterByMembers(List<UUID> memberIds);

    Specification<T> filterByMentorRole(String mentorRoleName);

    Pageable validatePageable(Pageable pageable);

    default Specification<T> withFilter(
            final Filter filter) {

        if (filter == null) {
            return (root, query, criteriaBuilder) -> null;
        }

        Specification<T> spec = (root, query, criteriaBuilder) -> null;

        if (filter.getGroupName() != null) {
            spec = spec.and(filterByName(filter.getGroupName()));
        }

        if (filter.getStartDateTo() != null
            && filter.getStartDateFrom() == null) {
            spec = spec.and(filterByStartDateTo(filter.getStartDateTo()));
        }

        if (filter.getStartDateFrom() != null
            && filter.getStartDateTo() == null) {
            spec = spec.and(filterByStartDateFrom(filter.getStartDateFrom()));
        }

        if (filter.getStartDateTo() != null
            && filter.getStartDateFrom() != null) {
            if (filter.getStartDateFrom().isAfter(filter.getStartDateTo())) {
                throw new IllegalArgumentException(
                        "startDateFrom must be before or equal to startDateTo");
            }
            spec = spec.and(filterByDateRange(filter.getStartDateTo(),
                    filter.getStartDateFrom()));
        }

        if (filter.getMemberIds() != null && !filter.getMemberIds().isEmpty()) {
            spec = spec.and(filterByMembers(filter.getMemberIds()));
        }

        if (filter.getMentor() != null) {
            spec = spec.and(filterByMentorRole(filter.getMentor()));
        }

        return spec;
    }
}
