package com.kordyk.arrangementservice.domain.group.repository;

import com.kordyk.arrangementservice.domain.group.entity.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupRepository extends JpaRepository<Group, UUID>,
        JpaSpecificationExecutor<Group> {

    @NonNull
    Optional<Group> findById(@NonNull UUID groupId);

    @NonNull
    @EntityGraph(attributePaths = {
            "members",
            "members.roles",
            "lessons",
            "schedule"})
    Page<Group> findAll(Specification<Group> spec, @NonNull Pageable pageable);

    @Query(
       "select g from Group g where function('DATE', g.scheduledFor) = :today")
    List<Group> findByScheduledFor(LocalDate today);

    static Pageable getPageable(final int page,
                                final int size,
                                final Sort sort) {
        if (sort != null) {
            return PageRequest.of(page, size, sort);
        } else {
            return PageRequest.of(page, size);
        }
    }

}
