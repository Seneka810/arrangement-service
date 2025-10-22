package com.kordyk.arrangementservice.common.event.model;

import java.util.UUID;

public record MemberAddEvent(
        UUID memberId,
        UUID groupId
) {
}
