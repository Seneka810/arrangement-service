package com.kordyk.arrangementservice.domain.group.service;

import com.kordyk.arrangementservice.common.filter.Filter;
import com.kordyk.arrangementservice.common.filter.FilterSpecification;
import com.kordyk.arrangementservice.common.webclient.WebClientService;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.classlesson.common.CourseMapper;
import com.kordyk.arrangementservice.domain.classlesson.dto.CourseResponseDto;
import com.kordyk.arrangementservice.domain.classlesson.entity.ClassLesson;
import com.kordyk.arrangementservice.domain.group.common.GroupMapper;
import com.kordyk.arrangementservice.domain.group.dto.GroupRequestDto;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.group.repository.GroupRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private WebClientService<CourseResponseDto> courseServiceWebClient;

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private FilterSpecification<Group> filterSpecification;

    @Mock
    private GroupMapper groupMapper;

    @Mock
    private AppPropertiesConfig appPropertiesConfig;

    @InjectMocks
    private GroupServiceImpl croupServiceImpl;

    private static final UUID GROUP_ID = UUID.randomUUID();
    private Group group;
    private GroupRequestDto groupRequestDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        croupServiceImpl = new GroupServiceImpl(groupRepository, courseServiceWebClient,
                courseMapper, filterSpecification, groupMapper, appPropertiesConfig);
        group = new Group();
        group.setId(GROUP_ID);
        group.setName("Test Group");
        groupRequestDto = new GroupRequestDto("Test Group", LocalDateTime.now());
    }

    @AfterEach
    void tearDown() {
        Mockito.reset(groupRepository);
        Mockito.reset(courseServiceWebClient);
        Mockito.reset(courseMapper);
    }

    @Test
    void createGroup_ShouldReturnSavedGroup_WhenValidInputsAreProvided() {
        // Arrange
        ClassLesson classLesson = new ClassLesson();
        classLesson.setSummary("Sample Course Lesson");
        classLesson.setGroups(new HashSet<>());
        group.addLesson(classLesson);

        CourseResponseDto courseDto = new CourseResponseDto("Sample Course", "Course Description", "Homework");

        List<CourseResponseDto> coursesResponse = List.of(courseDto);
        Flux<CourseResponseDto> coursesFlux =
                Flux.fromIterable(coursesResponse);

        // Stub
        when(courseServiceWebClient.fetchList()).thenReturn(coursesFlux);
        when(courseMapper.toEntity(courseDto)).thenReturn(classLesson);
        when(groupRepository.save(any(Group.class))).thenAnswer(
                invocation -> invocation.getArgument(0));
        when(groupMapper.toEntity(groupRequestDto)).thenReturn(group);

        // Act
        Group savedGroup =
                croupServiceImpl.createGroup(groupRequestDto);

        // Assert
        assertThat(savedGroup).isNotNull();
        assertThat(savedGroup.getName()).isEqualTo("Test Group");

        ArgumentCaptor<Group> groupCaptor =
                ArgumentCaptor.forClass(Group.class);
        verify(groupRepository, times(1)).save(groupCaptor.capture());
        Group capturedGroup = groupCaptor.getValue();

        assertThat(capturedGroup.getLessons()).contains(classLesson);
    }

    @Test
    void createGroup_ShouldHandleEmptyCourses_WhenWebClientReturnsNone() {
        // Arrange
        Flux<CourseResponseDto> emptyCoursesFlux = Flux.empty();

        // Stub
        when(courseServiceWebClient.fetchList()).thenReturn(emptyCoursesFlux);
        when(groupRepository.save(any(Group.class))).thenAnswer(
                invocation -> invocation.getArgument(0));
        when(groupMapper.toEntity(groupRequestDto)).thenReturn(group);

        // Act
        Group savedGroup =
                croupServiceImpl.createGroup(groupRequestDto);

        // Assert
        assertThat(savedGroup).isNotNull();
        assertThat(savedGroup.getName()).isEqualTo("Test Group");
        assertThat(savedGroup.getLessons()).isNull();

        verify(groupRepository, times(1)).save(any(Group.class));
    }

    @Test
    void updateGroup_ShouldUpdateGroupSuccessfully_WhenValidInputsAreProvided() {
        // Arrange
        GroupRequestDto updatedGroupRequestDto =
                new GroupRequestDto("Updated Group Name",
                        LocalDateTime.now());
        Group existingGroup = new Group();
        existingGroup.setName("Original Group Name");

        // Stub
        when(groupRepository.findById(GROUP_ID)).thenReturn(
                Optional.of(existingGroup));
        when(groupRepository.save(any(Group.class))).thenAnswer(
                invocation -> invocation.getArgument(0));

        // Act
        Group updatedGroup =
                croupServiceImpl.updateGroup(GROUP_ID, updatedGroupRequestDto);

        // Assert
        assertThat(updatedGroup).isNotNull();
        assertThat(updatedGroup.getName()).isEqualTo("Updated Group Name");
        verify(groupRepository, times(1)).save(existingGroup);
    }

    @Test
    void updateGroup_ShouldThrowException_WhenGroupIdIsInvalid() {
        // Arrange
        GroupRequestDto updatedGroupRequestDto =
                new GroupRequestDto("Updated Group Name",
                        LocalDateTime.now());

        // Stub
        when(groupRepository.findById(GROUP_ID)).thenReturn(
                Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> croupServiceImpl.updateGroup(
                        GROUP_ID, updatedGroupRequestDto));

        assertThat(exception).isNotNull();
        verify(groupRepository, never()).save(any(Group.class));
    }

    @Test
    void getGroup_ShouldReturnGroup_WhenGroupExists() {
        // Arrange
        when(groupRepository.findById(GROUP_ID)).thenReturn(
                Optional.of(group));

        // Act
        Group result = croupServiceImpl.getGroup(GROUP_ID);

        // Assert
        assertThat(result).isNotNull().isEqualTo(group);
        verify(groupRepository, times(1)).findById(GROUP_ID);
    }

    @Test
    void getGroup_ShouldThrowException_WhenGroupDoesNotExist() {
        // Arrange
        when(groupRepository.findById(GROUP_ID)).thenReturn(
                Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> croupServiceImpl.getGroup(GROUP_ID));
        verify(groupRepository, times(1)).findById(GROUP_ID);
    }


    @Test
    void getGroupList_ShouldReturnPagedGroups_WhenValidPageableAndFilterAreProvided() {
        // Arrange
        Pageable pageable = Mockito.mock(Pageable.class);
        Filter groupFilter = new Filter();
        group.setName("Test Group");
        group.setId(UUID.randomUUID());
        group.setScheduledFor(LocalDateTime.now());
        List<Group> groups = List.of(group);
        Page<Group> groupPage = Mockito.mock(Page.class);

        // Stub
        when(filterSpecification.validatePageable(pageable)).thenReturn(
                pageable);
        when(groupRepository.findAll(
                filterSpecification.withFilter(groupFilter), pageable))
                .thenReturn(groupPage);
        when(groupPage.getContent()).thenReturn(groups);

        // Act
        Page<Group> result =
                croupServiceImpl.getGroupList(pageable, groupFilter);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEqualTo(groups);
        verify(filterSpecification, times(1)).validatePageable(pageable);
        verify(groupRepository, times(1))
                .findAll(filterSpecification.withFilter(groupFilter), pageable);
    }

    @Test
    void getGroupList_ShouldHandleEmptyPage_WhenNoGroupsMatchFilter() {
        // Arrange
        Pageable pageable = Mockito.mock(Pageable.class);
        Filter groupFilter = new Filter();
        Page<Group> emptyPage = Mockito.mock(Page.class);

        // Stub
        when(filterSpecification.validatePageable(pageable)).thenReturn(
                pageable);
        when(groupRepository.findAll(
                filterSpecification.withFilter(groupFilter), pageable))
                .thenReturn(emptyPage);
        when(emptyPage.getContent()).thenReturn(List.of());

        // Act
        Page<Group> result =
                croupServiceImpl.getGroupList(pageable, groupFilter);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        verify(filterSpecification, times(1)).validatePageable(pageable);
        verify(groupRepository, times(1))
                .findAll(filterSpecification.withFilter(groupFilter), pageable);
    }
}