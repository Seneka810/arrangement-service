package iprody.arrangementservice.domain.member.common;

import iprody.arrangementservice.domain.member.dto.MemberResponseDto;
import iprody.arrangementservice.domain.member.dto.UserProfileResponseDto;
import iprody.arrangementservice.domain.member.entity.Member;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = MappingConstants.ComponentModel.SPRING
)
public interface MemberMapper {
    Member toEntity(UserProfileResponseDto userProfileResponseDto);

    UserProfileResponseDto toDtoUserProfile(Member member);

    MemberResponseDto toDto(Member member);
}
