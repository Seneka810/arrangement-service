package iprody.arrangementservice.domain.member.dto;

import iprody.arrangementservice.domain.member.entity.UserRole;

import java.util.Set;
import java.util.UUID;

public record MemberResponseDto(
        UUID id,
        String firstName,
        String lastName,
        String avatar,
        Boolean active,
        Set<UserRole> roles
) {
}
