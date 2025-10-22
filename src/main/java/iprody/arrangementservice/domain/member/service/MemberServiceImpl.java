package iprody.arrangementservice.domain.member.service;

import iprody.arrangementservice.common.exception.NotFoundException;
import iprody.arrangementservice.common.webclient.WebClientNotificationService;
import iprody.arrangementservice.common.webclient.WebClientService;
import iprody.arrangementservice.config.AppPropertiesConfig;
import iprody.arrangementservice.domain.group.entity.Group;
import iprody.arrangementservice.domain.group.service.GroupService;
import iprody.arrangementservice.domain.member.common.MemberMapper;
import iprody.arrangementservice.domain.member.dto.UserProfileResponseDto;
import iprody.arrangementservice.domain.member.entity.Member;
import iprody.arrangementservice.domain.member.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MemberServiceImpl implements MemberService {
    private final MemberRepository memberRepository;
    private final WebClientService<UserProfileResponseDto> userProfileClient;
    private final WebClientNotificationService webClientNotificationService;
    private final MemberMapper memberMapper;
    private final GroupService groupService;
    private final AppPropertiesConfig appPropertiesConfig;

    public MemberServiceImpl(
            final MemberRepository memberRepository,
            final WebClientService<UserProfileResponseDto> userProfileClient,
            final WebClientNotificationService webClientNotificationService,
            final MemberMapper memberMapper,
            final GroupService groupService,
            final AppPropertiesConfig appPropertiesConfig) {
        this.memberRepository = memberRepository;
        this.userProfileClient = userProfileClient;
        this.webClientNotificationService = webClientNotificationService;
        this.memberMapper = memberMapper;
        this.groupService = groupService;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    @Transactional
    public Member addMember(final UUID memberId, final UUID groupId) {
        Group group = groupService.getGroup(groupId);
        UserProfileResponseDto userProfile = findUserProfile(memberId);

        Member member = memberMapper.toEntity(userProfile);
        member.setProperties(memberId, group);

        if (userProfile != null) {
            sendNotification(userProfile);
        }

        return memberRepository.save(member);
    }

    @Override
    @Transactional
    public void inactivateMember(final UUID memberId) {
        memberRepository.inactivateMember(memberId);
    }

    @Override
    public Member getMemberById(final UUID memberId) {
        return memberRepository.findById(memberId).orElseThrow(() ->
                new NotFoundException(memberId,
                        appPropertiesConfig.exception().memberNotFound()));
    }

    @Override
    public List<Member> getMembersByGroupIds(final List<UUID> groupIds) {
        return memberRepository.findByGroupIds(groupIds);
    }

    private void sendNotification(final UserProfileResponseDto userProfile) {

        webClientNotificationService
                .sendNotification(userProfile)
                .block();
    }

    private UserProfileResponseDto findUserProfile(final UUID memberId) {
        return userProfileClient
                .fetchById(String.valueOf(memberId))
                .onErrorResume(e -> {
                    throw new NotFoundException(
                            memberId,
                            appPropertiesConfig.exception().memberNotFound());
                })
                .block();
    }
}
