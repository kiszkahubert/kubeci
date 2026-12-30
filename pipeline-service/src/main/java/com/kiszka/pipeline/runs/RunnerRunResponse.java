package com.kiszka.pipeline.runs;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RunnerRunResponse {
    private Long id;
    private Long pipelineId;
    private String pipelineName;
    private String repoUrl;
    private String branch;
    private BigDecimal cpuLimitCores;
    private Integer memoryLimitMb;
    private RunStatus status;
    private boolean cancelRequested;
    private String k8sJobName;
    private List<RunnerStepResponse> steps;
}