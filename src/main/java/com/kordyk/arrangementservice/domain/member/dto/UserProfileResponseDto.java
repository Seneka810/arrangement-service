package com.kordyk.arrangementservice.domain.member.dto;

import com.kordyk.arrangementservice.domain.member.entity.UserRole;

import java.util.Set;

public record UserProfileResponseDto(
        String memberId,
        String firstName,
        String lastName,
        String email,
        String avatar,
        Boolean active,
        Set<UserRole> roles
) {
}
