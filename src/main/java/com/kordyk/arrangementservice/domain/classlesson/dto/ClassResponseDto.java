package com.kordyk.arrangementservice.domain.classlesson.dto;

import java.util.UUID;

public record ClassResponseDto(
        UUID id,
        String summary,
        String description,
        String homework
) {
}
