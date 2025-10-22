package com.kordyk.arrangementservice.api;

import com.kordyk.arrangementservice.common.exception.ApiErrorResponse;
import com.kordyk.arrangementservice.common.filter.Filter;
import com.kordyk.arrangementservice.common.validator.BodyValidators;
import com.kordyk.arrangementservice.domain.group.dto.GroupRequestDto;
import com.kordyk.arrangementservice.domain.group.dto.GroupResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

import static com.kordyk.arrangementservice.common.validator.ValidationConstant.PAGE_MIN_SIZE;

@Tag(name = "Group API", description = "API for managing and retrieving groups")
@ApiResponse(
        responseCode = "401",
        description = "Unauthorized. The request requires user authentication.",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)
        )
)
@ApiResponse(
        responseCode = "500",
        description = "Internal server error",
        content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class))

)
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize(value = "hasAnyRole('ADMIN', 'MANAGER')")
@RequestMapping("/groups")
public interface GroupApi {
    @Operation(
            summary = "Get a paginated list of groups",
            description = "Retrieve a paginated list of groups based on "
                          + "the specified group filter",
            parameters = {
                    @Parameter(name = "X-Trace-Id", description = "Trace ID",
                            in = ParameterIn.HEADER),
                    @Parameter(name = "page",
                            description = "Page number (0-based)",
                            in = ParameterIn.QUERY,
                            required = true,
                            schema = @Schema(
                                    type = "integer",
                                    example = "0",
                                    minimum = "0")),
                    @Parameter(name = "size",
                            description = "Number of items per page",
                            in = ParameterIn.QUERY,
                            required = true,
                            schema = @Schema(
                                    type = "integer",
                                    example = "10",
                                    minimum = "10")),
                    @Parameter(name = "sort",
                            description =
                                    "Sorting criteria: property(,asc|desc). "
                                    + "Default order is ascending.",
                            in = ParameterIn.QUERY,
                            schema = @Schema(
                                    type = "string",
                                    example = "name,asc"))
            }

    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Successful operation",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = Page.class))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request parameters",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            )
    })
    @GetMapping
    ResponseEntity<Page<GroupResponseDto>> getGroups(
            @Parameter(description = "Filters to apply for retrieving groups")
            Filter groupFilter,
            @Parameter(hidden = true)
            @PositiveOrZero int page,
            @Parameter(hidden = true)
            @Min(PAGE_MIN_SIZE) int size,
            @Parameter(hidden = true) Sort sort);

    @Operation(
            summary = "Create a new group",
            description = "Creates a group"
                          + " and returns the created group information.",
            parameters = {
                    @Parameter(name = "X-Trace-Id", description = "Trace ID",
                            in = ParameterIn.HEADER)
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Group successfully created",
                    content = @Content(
                       mediaType = "application/json",
                       schema = @Schema(implementation = GroupResponseDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input, validation failure",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))

            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Courses not found with",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            )

    })
    @PostMapping
    ResponseEntity<GroupResponseDto> createGroup(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Group creation request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = GroupRequestDto.class)
                    )
            )
            @Validated(BodyValidators.OnCreate.class)
            @RequestBody GroupRequestDto group);

    @Operation(
            summary = "Update a group",
            description = "Updates an existing group based on the provided "
                          + "`id` and new group details.",
            parameters = {
                    @Parameter(name = "X-Trace-Id", description = "Trace ID",
                            in = ParameterIn.HEADER)
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "The group was successfully updated.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = GroupResponseDto.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request, check the input data "
                                  + "for errors.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Group not found with the specified `id`.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            ),


            @ApiResponse(
                    responseCode = "422",
                    description =
                      "Failed to process the update due to validation error.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            )
    })
    @PutMapping("/{id}")
    ResponseEntity<GroupResponseDto> updateGroup(
            @Parameter(description = "The unique identifier of the group",
                    required = true)
            @PathVariable UUID id,
            @Validated(BodyValidators.OnUpdate.class)
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "The details of the group to update.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = GroupRequestDto.class)
                    )
            )
            @RequestBody GroupRequestDto group);
}
