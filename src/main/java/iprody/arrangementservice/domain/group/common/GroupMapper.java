package iprody.arrangementservice.domain.group.common;

import iprody.arrangementservice.domain.group.dto.GroupRequestDto;
import iprody.arrangementservice.domain.group.dto.GroupResponseDto;
import iprody.arrangementservice.domain.group.entity.Group;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING
)
public interface GroupMapper {
    Group toEntity(GroupRequestDto groupRequestDto);

    GroupResponseDto toDto(Group group);
}
