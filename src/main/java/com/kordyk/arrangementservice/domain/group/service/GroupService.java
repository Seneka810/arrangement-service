package com.kordyk.arrangementservice.domain.group.service;

import com.kordyk.arrangementservice.common.filter.Filter;
import com.kordyk.arrangementservice.domain.group.dto.GroupRequestDto;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GroupService {
    Group createGroup(GroupRequestDto group);

    Group getGroup(UUID groupId);

    Group updateGroup(UUID groupId, GroupRequestDto group);

    Page<Group> getGroupList(
            Pageable pageable, Filter groupFilter);

    List<Group> getScheduledGroups(LocalDate today);
}
