package com.kiszka.pipeline.runs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/internal/runs")
@RequiredArgsConstructor
@Slf4j
@SecurityRequirement(name = "Bearer Authentication")
public class RunnerController {

    private final RunnerService runnerService;

    @PostMapping("/claim")
    @PreAuthorize("hasRole('RUNNER')")
    @Tag(name = "runner (internal)", description = "Endpoints used only by runner-service")
    @Operation(
            summary = "Claim next queued run",
            description = "Takes the oldest QUEUED run, marks it as RUNNING and returns everything needed to execute it. Role: RUNNER"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Run claimed",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = RunnerRunResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "The queue is empty",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have the required role",
                    content = @Content
            )
    })
    public ResponseEntity<RunnerRunResponse> claimNextRun() {
        return runnerService.claimNextRun()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('RUNNER')")
    @Tag(name = "runner (internal)")
    @Operation(
            summary = "Retrieve run for runner",
            description = "Returns the run with its steps; the runner uses it to check cancelRequested. Role: RUNNER"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Run found",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = RunnerRunResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have the required role",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Run with given ID does not exist",
                    content = @Content
            )
    })
    public ResponseEntity<RunnerRunResponse> getRun(
            @Parameter(description = "ID of the run", required = true, example = "1") @PathVariable Long id)
    {
        return ResponseEntity.ok(runnerService.getRun(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('RUNNER')")
    @Tag(name = "runner (internal)")
    @Operation(
            summary = "Update run",
            description = "Saves the Kubernetes job name and/or finishes the run with status SUCCESS, FAILED or CANCELLED. "
                    + "Steps that did not finish are marked as SKIPPED. Role: RUNNER"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Run updated",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = RunnerRunResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation of request data failed",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have the required role",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Run with given ID does not exist",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Run is not running or the status is not a final status",
                    content = @Content
            )
    })
    public ResponseEntity<RunnerRunResponse> updateRun(
            @Parameter(description = "ID of the run", required = true, example = "1") @PathVariable Long id,
            @Valid @RequestBody RunUpdateRequest request)
    {
        return ResponseEntity.ok(runnerService.updateRun(id, request));
    }

    @PatchMapping("/{id}/steps/{orderIndex}")
    @PreAuthorize("hasRole('RUNNER')")
    @Tag(name = "runner (internal)")
    @Operation(
            summary = "Update step",
            description = "Saves the status, exit code and log of one step of a running run. Role: RUNNER"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Step updated",
                    content = {
                            @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = RunnerRunResponse.class)
                            )}
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Validation of request data failed",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "User is not authenticated",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "User does not have the required role",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Run or step does not exist",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Run is not running",
                    content = @Content
            )
    })
    public ResponseEntity<RunnerRunResponse> updateStep(
            @Parameter(description = "ID of the run", required = true, example = "1") @PathVariable Long id,
            @Parameter(description = "Order of the step (orderIndex)", required = true, example = "1") @PathVariable Integer orderIndex,
            @Valid @RequestBody StepUpdateRequest request)
    {
        return ResponseEntity.ok(runnerService.updateStep(id, orderIndex, request));
    }
}