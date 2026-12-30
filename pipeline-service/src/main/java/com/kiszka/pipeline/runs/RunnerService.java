package com.kiszka.pipeline.runs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RunnerService {

    private static final int MAX_LOG_LENGTH = 65536;

    private final RunRepository runRepository;

    public Optional<RunnerRunResponse> claimNextRun() {
        return runRepository.findFirstByStatusOrderByCreatedAtAsc(RunStatus.QUEUED)
                .map(run -> {
                    run.setStatus(RunStatus.RUNNING);
                    run.setStartedAt(LocalDateTime.now());
                    log.info("Run with ID {} was claimed by the runner", run.getId());
                    return mapToRunnerResponse(runRepository.saveAndFlush(run));
                });
    }

    public RunnerRunResponse getRun(Long id) {
        log.info("Runner retrieves run with ID {}", id);
        return mapToRunnerResponse(findRun(id));
    }

    public RunnerRunResponse updateRun(Long id, RunUpdateRequest request) {
        log.info("Runner updates run with ID {}: status {}, job {}", id, request.getStatus(), request.getK8sJobName());
        Run run = findRun(id);
        checkRunning(run);

        if (request.getK8sJobName() != null) {
            run.setK8sJobName(request.getK8sJobName());
        }

        if (request.getStatus() != null) {
            List<RunStatus> finalStatuses = List.of(RunStatus.SUCCESS, RunStatus.FAILED, RunStatus.CANCELLED);
            if (!finalStatuses.contains(request.getStatus())) {
                throw new InvalidRunStateException("Runner can finish a run only with status SUCCESS, FAILED or CANCELLED");
            }
            run.setStatus(request.getStatus());
            run.setFinishedAt(LocalDateTime.now());

            for (StepRun stepRun : run.getStepRuns()) {
                if (stepRun.getStatus() == StepStatus.PENDING || stepRun.getStatus() == StepStatus.RUNNING) {
                    stepRun.setStatus(StepStatus.SKIPPED);
                    stepRun.setFinishedAt(LocalDateTime.now());
                }
            }
        }

        return mapToRunnerResponse(runRepository.saveAndFlush(run));
    }

    public RunnerRunResponse updateStep(Long runId, Integer orderIndex, StepUpdateRequest request) {
        log.info("Runner updates step {} of run with ID {}: status {}", orderIndex, runId, request.getStatus());
        Run run = findRun(runId);
        checkRunning(run);

        StepRun stepRun = run.getStepRuns()
                .stream()
                .filter(s -> s.getOrderIndex().equals(orderIndex))
                .findFirst()
                .orElseThrow(() -> new StepRunNotFoundException(
                        "Run with ID " + runId + " has no step with order " + orderIndex));

        stepRun.setStatus(request.getStatus());

        if (request.getStatus() == StepStatus.RUNNING && stepRun.getStartedAt() == null) {
            stepRun.setStartedAt(LocalDateTime.now());
        }
        if (request.getStatus() == StepStatus.SUCCESS
                || request.getStatus() == StepStatus.FAILED
                || request.getStatus() == StepStatus.SKIPPED) {
            stepRun.setFinishedAt(LocalDateTime.now());
        }
        if (request.getExitCode() != null) {
            stepRun.setExitCode(request.getExitCode());
        }
        if (request.getLog() != null) {
            stepRun.setLog(trimLog(request.getLog()));
        }

        return mapToRunnerResponse(runRepository.saveAndFlush(run));
    }

    private Run findRun(Long id) {
        return runRepository.findById(id)
                .orElseThrow(() -> new RunNotFoundException("Run with ID " + id + " was not found"));
    }

    private void checkRunning(Run run) {
        if (run.getStatus() != RunStatus.RUNNING) {
            throw new InvalidRunStateException("Run with ID " + run.getId()
                    + " is not running, its status is " + run.getStatus());
        }
    }

    private String trimLog(String log) {
        if (log.length() <= MAX_LOG_LENGTH) {
            return log;
        }
        return log.substring(log.length() - MAX_LOG_LENGTH);
    }

    private RunnerRunResponse mapToRunnerResponse(Run run) {
        RunnerRunResponse response = new RunnerRunResponse();
        response.setId(run.getId());
        response.setPipelineId(run.getPipeline().getId());
        response.setPipelineName(run.getPipeline().getName());
        response.setRepoUrl(run.getPipeline().getRepoUrl());
        response.setBranch(run.getPipeline().getBranch());
        response.setCpuLimitCores(run.getPipeline().getProject().getCpuLimitCores());
        response.setMemoryLimitMb(run.getPipeline().getProject().getMemoryLimitMb());
        response.setStatus(run.getStatus());
        response.setCancelRequested(run.isCancelRequested());
        response.setK8sJobName(run.getK8sJobName());
        response.setSteps(run.getStepRuns()
                .stream()
                .map(this::mapStepToRunnerResponse)
                .collect(Collectors.toList()));
        return response;
    }

    private RunnerStepResponse mapStepToRunnerResponse(StepRun stepRun) {
        RunnerStepResponse response = new RunnerStepResponse();
        response.setOrderIndex(stepRun.getOrderIndex());
        response.setName(stepRun.getName());
        response.setImage(stepRun.getImage());
        response.setCommand(stepRun.getCommand());
        response.setTimeoutSeconds(stepRun.getTimeoutSeconds());
        response.setStatus(stepRun.getStatus());
        return response;
    }
}