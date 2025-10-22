package iprody.arrangementservice.domain.member.dto;

import java.util.UUID;

public record MemberRequestDto(
        UUID memberId,
        UUID groupId
) {
}
