package iprody.arrangementservice.api;

import iprody.arrangementservice.common.filter.Filter;
import iprody.arrangementservice.domain.group.common.GroupMapper;
import iprody.arrangementservice.domain.group.dto.GroupRequestDto;
import iprody.arrangementservice.domain.group.dto.GroupResponseDto;
import iprody.arrangementservice.domain.group.entity.Group;
import iprody.arrangementservice.domain.group.service.GroupService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static iprody.arrangementservice.domain.group.repository.GroupRepository.getPageable;

@RestController
public class GroupApiController implements GroupApi {
    private final GroupService groupService;
    private final GroupMapper groupMapper;

    public GroupApiController(final GroupService groupService,
                              final GroupMapper groupMapper) {
        this.groupService = groupService;
        this.groupMapper = groupMapper;
    }

    @Override
    public ResponseEntity<Page<GroupResponseDto>> getGroups(
            final Filter groupFilter,
            final int page, final int size, final Sort sort) {

        Pageable pageable = getPageable(page, size, sort);

        Page<GroupResponseDto> groupList = groupService
                .getGroupList(pageable, groupFilter)
                .map(groupMapper::toDto);
        return new ResponseEntity<>(groupList, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<GroupResponseDto> createGroup(
            final GroupRequestDto group) {
        Group createdGroup = groupService.createGroup(group);
        return new ResponseEntity<>(
                groupMapper.toDto(createdGroup), HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<GroupResponseDto> updateGroup(
            final UUID id, final GroupRequestDto group) {
        Group updatedGroup = groupService.updateGroup(id, group);
        return new ResponseEntity<>(
                groupMapper.toDto(updatedGroup), HttpStatus.OK);
    }
}
