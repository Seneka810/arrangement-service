package com.kordyk.arrangementservice.domain.member.service;

import com.kordyk.arrangementservice.common.exception.NotFoundException;
import com.kordyk.arrangementservice.common.webclient.WebClientNotificationService;
import com.kordyk.arrangementservice.common.webclient.WebClientService;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.group.service.GroupService;
import com.kordyk.arrangementservice.domain.member.common.MemberMapper;
import com.kordyk.arrangementservice.domain.member.dto.UserProfileResponseDto;
import com.kordyk.arrangementservice.domain.member.entity.Member;
import com.kordyk.arrangementservice.domain.group.entity.Group;
import com.kordyk.arrangementservice.domain.member.entity.UserRole;
import com.kordyk.arrangementservice.domain.member.repository.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private WebClientService<UserProfileResponseDto> userProfileServiceWebClient;

    @Mock
    private WebClientNotificationService webClientNotificationService;

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private GroupService groupService;

    @Mock
    private AppPropertiesConfig appPropertiesConfig;

    @InjectMocks
    private MemberServiceImpl memberServiceImpl;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        memberServiceImpl =
                new MemberServiceImpl(
                        memberRepository,
                        userProfileServiceWebClient,
                        webClientNotificationService,
                        memberMapper,
                        groupService,
                        appPropertiesConfig);
    }

    @AfterEach
    void tearDown() {
        Mockito.reset(memberRepository);
        Mockito.reset(userProfileServiceWebClient);
        Mockito.reset(memberMapper);
        Mockito.reset(groupService);
    }

    @Test
    void addMember_ShouldCreated_WhenReturnsSavedMember() {
        // Arrange
        UUID memberId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        UserProfileResponseDto userProfile =
                new UserProfileResponseDto(
                        memberId.toString(),
                        "User 1",
                        "Last Name 1",
                        "test@email.com",
                        null,
                        true,
                        Set.of(UserRole.MENTOR));

        Member mappedMember = new Member();
        mappedMember.setFirstName("John");
        mappedMember.setLastName("Doe");
        mappedMember.setActive(true);
        mappedMember.setRoles(Set.of());
        mappedMember.setGroup(new Group());

        Member savedMember = new Member();
        savedMember.setId(memberId);
        savedMember.setFirstName("John");
        savedMember.setLastName("Doe");
        savedMember.setActive(true);
        savedMember.setRoles(Set.of());
        savedMember.setGroup(new Group());

        // Stub
        when(groupService.getGroup(groupId)).thenReturn(new Group());
        when(userProfileServiceWebClient.fetchById(memberId.toString())).thenReturn(
                Mono.just(userProfile));
        Mockito.mock(UserProfileResponseDto.class);
        when(webClientNotificationService.sendNotification(any(UserProfileResponseDto.class))).thenReturn(Mono.empty());
        when(memberMapper.toEntity(userProfile)).thenReturn(mappedMember);
        when(memberRepository.save(mappedMember)).thenReturn(savedMember);

        // Act
        Member result = memberServiceImpl.addMember(memberId, groupId);

        // Assert
        assertNotNull(result);
        assertEquals(savedMember.getId(), result.getId());
        assertEquals(savedMember.getFirstName(), result.getFirstName());
        assertEquals(savedMember.getLastName(), result.getLastName());
        assertEquals(savedMember.getActive(), result.getActive());
        verify(userProfileServiceWebClient, times(1)).fetchById(memberId.toString());
        verify(memberMapper, times(1)).toEntity(userProfile);
        verify(memberRepository, times(1)).save(mappedMember);
    }

    @Test
    void getMemberById_ShouldFetch_WhenReturnsMember() {
        // Arrange
        UUID memberId = UUID.randomUUID();

        Member foundMember = new Member();
        foundMember.setId(memberId);
        foundMember.setFirstName("John");
        foundMember.setLastName("Doe");
        foundMember.setActive(true);
        foundMember.setRoles(Set.of());
        foundMember.setGroup(new Group());

        // Stub
        when(memberRepository.findById(memberId)).thenReturn(Optional.of(foundMember));

        // Act
        Member result = memberServiceImpl.getMemberById(memberId);

        // Assert
        assertNotNull(result);
        assertEquals(foundMember.getId(), result.getId());
        assertEquals(foundMember.getFirstName(), result.getFirstName());
        assertEquals(foundMember.getLastName(), result.getLastName());
        assertEquals(foundMember.getActive(), result.getActive());
        verify(memberRepository, times(1)).findById(memberId);
    }

    @Test
    void getMemberById_ShouldReturnMemberNotFound_WhenReturnsNull() {
        // Arrange
        UUID memberId = UUID.randomUUID();

        // Mock the ExceptionConfig
        AppPropertiesConfig.ExceptionConfig exceptionConfig = Mockito.mock(AppPropertiesConfig.ExceptionConfig.class);
        when(appPropertiesConfig.exception()).thenReturn(exceptionConfig);
        when(exceptionConfig.memberNotFound()).thenReturn("Member not found");

        // Stub
        when(memberRepository.findById(memberId)).thenReturn(Optional.empty());

        // Act & Assert
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> memberServiceImpl.getMemberById(memberId));

        assertEquals("Member not found", exception.getMessage());
        verify(memberRepository, times(1)).findById(memberId);

    }

    @Test
    void inactivateMember_ShouldSetActiveFalse_WhenInactivateMember() {
        // Arrange
        UUID memberId = UUID.randomUUID();

        // Act
        memberServiceImpl.inactivateMember(memberId);

        // Assert
        verify(memberRepository, times(1)).inactivateMember(memberId);
    }
}