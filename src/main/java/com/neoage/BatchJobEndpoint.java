package com.neoage;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.boot.actuate.endpoint.annotation.*;
import org.springframework.stereotype.Component;

@Component
@Endpoint(id = "batchJob")
@RequiredArgsConstructor
public class BatchJobEndpoint {

    private final JobLauncher jobLauncher;

    private final Job job;

    private final JobOperator jobOperator;

    @ReadOperation
    public String status() {
        return "Batch Job Endpoint is active.";
    }

    @WriteOperation
    public String startJob(@Selector String jobName) {
        final var jobParameters = new JobParametersBuilder()
                .addLong("startAt", System.currentTimeMillis())
                .toJobParameters();
        try {
            jobLauncher.run(job, jobParameters);
            return "Job started: " + jobName;
        } catch (JobExecutionAlreadyRunningException
                 | JobRestartException
                 | JobInstanceAlreadyCompleteException
                 | JobParametersInvalidException e) {
            return "Failed to start job: " + e.getMessage();
        }
    }

    @DeleteOperation
    public String stopJob(@Selector String jobExecutionId) {
        try {
            return jobOperator.stop(Long.parseLong(jobExecutionId))
                    ? "Job stopped" : "Failed to stop job";
        } catch (Exception e) {
            return "Error stopping job: " + e.getMessage();
        }
    }
}
