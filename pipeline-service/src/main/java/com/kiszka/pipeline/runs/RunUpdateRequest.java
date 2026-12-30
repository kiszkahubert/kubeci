package com.kiszka.pipeline.runs;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RunUpdateRequest {

    @Schema(description = "Final run status: SUCCESS, FAILED or CANCELLED. Leave empty to change only the job name",
            example = "SUCCESS")
    private RunStatus status;

    @Schema(description = "Name of the Kubernetes Job that executes the run", example = "kubeci-run-15")
    @Size(max = 63, message = "Job name must have at most 63 characters")
    @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$",
            message = "Job name may contain lowercase letters, digits and '-', and must start and end with a letter or digit")
    private String k8sJobName;
}