package com.kiszka.pipeline.runs;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StepUpdateRequest {

    @Schema(description = "New step status: RUNNING, SUCCESS, FAILED or SKIPPED", example = "SUCCESS")
    @NotNull(message = "Step status is required")
    private StepStatus status;

    @Schema(description = "Container exit code; 0 means success", example = "0")
    @Min(value = 0, message = "Exit code must be at least 0")
    @Max(value = 255, message = "Exit code must be at most 255")
    private Integer exitCode;

    @Schema(description = "Step output; only the last 64 KB are stored", example = "[INFO] BUILD SUCCESS")
    private String log;
}