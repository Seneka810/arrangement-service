package iprody.arrangementservice.domain.classlesson.common;

import iprody.arrangementservice.domain.classlesson.dto.CourseResponseDto;
import iprody.arrangementservice.domain.classlesson.entity.ClassLesson;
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
