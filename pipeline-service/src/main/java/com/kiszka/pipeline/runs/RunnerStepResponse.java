package com.kiszka.pipeline.runs;

import lombok.Data;

@Data
public class RunnerStepResponse {
    private Integer orderIndex;
    private String name;
    private String image;
    private String command;
    private Integer timeoutSeconds;
    private StepStatus status;
}