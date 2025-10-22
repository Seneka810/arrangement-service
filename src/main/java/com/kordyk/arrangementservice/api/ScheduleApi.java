package com.kordyk.arrangementservice.api;

import com.kordyk.arrangementservice.common.exception.ApiErrorResponse;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleCreateRequestDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleResponseDto;
import com.kordyk.arrangementservice.domain.schedule.dto.ScheduleUpdateRequestDto;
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

@Tag(name = "Schedule API",
        description = "API for managing and retrieving schedule")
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
@RequestMapping("/schedule")
public interface ScheduleApi {

    @Operation(summary = "Set schedule for group",
            description = "Creates or updates a schedule for a specified "
                          + "group based on the provided group ID.",
            parameters = {
                @Parameter(name = "X-Trace-Id", description = "Trace ID",
                    in = ParameterIn.HEADER)
            }
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201",
                    description = "Schedule set successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation =
                                    ScheduleResponseDto.class))),
            @ApiResponse(responseCode = "400",
                    description = "Invalid input data",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404",
                    description = "Group not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            )
    })

    @PostMapping
    ResponseEntity<ScheduleResponseDto> setScheduleForGroup(
            @Parameter(description = "Schedule data to set", required = true)
            @Validated
            @RequestBody ScheduleCreateRequestDto schedule);


    @Operation(
            summary = "Update schedule for group",
            description = "Updates an existing schedule for a "
                         + "specified group based on the provided schedule ID.",
            parameters = {
                    @Parameter(name = "X-Trace-Id", description = "Trace ID",
                            in = ParameterIn.HEADER)
            }
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Schedule updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation =
                                    ScheduleResponseDto.class))),

            @ApiResponse(responseCode = "400",
                    description = "Invalid input data",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404",
                    description = "Schedule not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class))
            )
    })

    @PutMapping("/{id}")
    ResponseEntity<ScheduleResponseDto> updateScheduleForGroup(
            @Parameter(description =
                    "Unique identifier of the schedule", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated schedule data", required = true)
            @Validated @RequestBody ScheduleUpdateRequestDto schedule);
}
