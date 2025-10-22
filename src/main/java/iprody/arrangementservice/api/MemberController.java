package iprody.arrangementservice.api;

import iprody.arrangementservice.domain.member.dto.MemberRequestDto;
import iprody.arrangementservice.domain.member.dto.MemberResponseDto;
import iprody.arrangementservice.domain.member.entity.Member;
import iprody.arrangementservice.domain.member.common.MemberMapper;
import iprody.arrangementservice.domain.member.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class MemberController implements MemberApi {
    private final MemberService memberService;
    private final MemberMapper memberMapper;

    public MemberController(final MemberService memberService,
                            final MemberMapper memberMapper) {
        this.memberService = memberService;
        this.memberMapper = memberMapper;
    }

    @Override
    public ResponseEntity<MemberResponseDto> addMember(
            final MemberRequestDto member) {
        Member savedMember =
                memberService.addMember(member.memberId(), member.groupId());
        return new ResponseEntity<>(
                memberMapper.toDto(savedMember), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Void> inactivateMember(final UUID id) {
        memberService.inactivateMember(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
