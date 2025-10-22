package com.kordyk.arrangementservice.api;

import com.kordyk.arrangementservice.common.exception.ApiErrorResponse;
import com.kordyk.arrangementservice.domain.member.dto.MemberRequestDto;
import com.kordyk.arrangementservice.domain.member.dto.MemberResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@Tag(name = "Member API",
        description = "API for managing and retrieving members")
@ApiResponse(
        responseCode = "401",
        description = "Unauthorized. The request requires user authentication.",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)
        )
)
@ApiResponse(responseCode = "500",
        description = "Internal server error",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                        implementation = ApiErrorResponse.class))
)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize(value = "hasAnyRole('ADMIN', 'MANAGER')")
@RequestMapping("/members")
public interface MemberApi {
    @Operation(
            summary = "Add a member to a group",
            description = "Adds a new member to an existing group "
                          + "specified by the group ID.",
            parameters = {
                    @Parameter(name = "X-Trace-Id", description = "Trace ID",
                            in = ParameterIn.HEADER)
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Member successfully added to the group",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = MemberResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad Request. Member information is invalid.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Member with the given ID not found.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            )
    })
    @PostMapping
    ResponseEntity<MemberResponseDto> addMember(
            @Validated
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Details of the member to be added",
                    required = true,
                    content = @Content(
                       mediaType = "application/json",
                       schema = @Schema(implementation = MemberRequestDto.class)
                    )
            )
            @RequestBody MemberRequestDto member);

    @Operation(
            summary = "Inactivate a Member",
            description = "Marks a member as inactive by their ID.",
            parameters = {
                    @Parameter(name = "X-Trace-Id", description = "Trace ID",
                            in = ParameterIn.HEADER)
            }
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Member successfully inactivated"
            ),
            @ApiResponse(responseCode = "404",
                    description = "Member not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "400",
                    description = "Invalid member ID format",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}/inactivate")
    ResponseEntity<Void> inactivateMember(@PathVariable UUID id);
}
