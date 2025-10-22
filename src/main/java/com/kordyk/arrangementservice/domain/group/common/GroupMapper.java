package com.kordyk.arrangementservice.domain.group.common;

import com.kordyk.arrangementservice.domain.group.dto.GroupRequestDto;
import com.kordyk.arrangementservice.domain.group.dto.GroupResponseDto;
import com.kordyk.arrangementservice.domain.group.entity.Group;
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
