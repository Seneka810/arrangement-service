package com.kordyk.arrangementservice.domain.classlesson.common;

import com.kordyk.arrangementservice.domain.classlesson.dto.CourseResponseDto;
import com.kordyk.arrangementservice.domain.classlesson.entity.ClassLesson;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    componentModel = MappingConstants.ComponentModel.SPRING
)
public interface CourseMapper {
    ClassLesson toEntity(CourseResponseDto courseResponseDto);

    CourseResponseDto toDto(ClassLesson classLesson);
}
