package com.kordyk.arrangementservice.domain.group.service;

import com.kordyk.arrangementservice.common.exception.NotFoundException;
import com.kordyk.arrangementservice.common.filter.Filter;
import com.kordyk.arrangementservice.common.filter.FilterSpecification;
import com.kordyk.arrangementservice.common.webclient.WebClientService;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.classlesson.common.CourseMapper;
import com.kordyk.arrangementservice.domain.classlesson.dto.CourseResponseDto;
import com.kordyk.arrangementservice.domain.group.common.GroupMapper;
import com.kordyk.arrangementservice.domain.group.dto.GroupRequestDto;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.group.repository.GroupRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final WebClientService<CourseResponseDto> courseServiceWebClient;
    private final CourseMapper courseMapper;
    private final FilterSpecification<Group> filterSpecification;
    private final GroupMapper groupMapper;
    private final AppPropertiesConfig appPropertiesConfig;

    public GroupServiceImpl(
            final GroupRepository groupRepository,
            final WebClientService<CourseResponseDto> courseServiceWebClient,
            final CourseMapper courseMapper,
            final FilterSpecification<Group> filterSpecification,
            final GroupMapper groupMapper,
            final AppPropertiesConfig appPropertiesConfig) {
        this.groupRepository = groupRepository;
        this.courseServiceWebClient = courseServiceWebClient;
        this.courseMapper = courseMapper;
        this.filterSpecification = filterSpecification;
        this.groupMapper = groupMapper;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    @Transactional
    public Group createGroup(final GroupRequestDto groupRequestDto) {
        Group group = groupMapper.toEntity(groupRequestDto);
        List<CourseResponseDto> courses =
                courseServiceWebClient.fetchList()
                        .onErrorResume(e -> {
                            throw new NotFoundException(null, e.getMessage());
                        })
                        .collectList()
                        .block();
        if (courses != null) {
            courses.stream().map(courseMapper::toEntity).forEach(
                    group::addLesson);
        }

        return groupRepository.save(group);
    }

    @Override
    public Group getGroup(final UUID groupId) {
        Optional<Group> group = groupRepository.findById(groupId);
        return group.orElseThrow(() -> new NotFoundException(
                groupId, appPropertiesConfig.exception().groupNotFound()));
    }

    @Override
    @Transactional
    public Group updateGroup(
            final UUID id,  final GroupRequestDto groupRequestDto) {
        Group group = groupRepository.findById(id).orElseThrow(() ->
                new NotFoundException(
                id, appPropertiesConfig.exception().groupNotFound()));
        BeanUtils.copyProperties(groupRequestDto, group);
        return groupRepository.save(group);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Group> getGroupList(final Pageable pageable,
                                    final Filter groupFilter) {
        Pageable validatedPageable =
                filterSpecification.validatePageable(pageable);

        return groupRepository.findAll(filterSpecification.withFilter(
                                groupFilter), validatedPageable);

    }

    @Override
    public List<Group> getScheduledGroups(final LocalDate today) {
        return groupRepository.findByScheduledFor(today);
    }
}
