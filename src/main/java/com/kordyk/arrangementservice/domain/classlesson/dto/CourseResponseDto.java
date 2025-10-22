package com.kordyk.arrangementservice.domain.classlesson.dto;

public record CourseResponseDto(
        String summary,
        String description,
        String homework) {
    public CourseResponseDto(final String summary,
                             final String description,
                             final String homework) {
        this.summary = summary;
        this.description = description;
        this.homework = homework;
    }
}
