package com.harsh.scheduler.service;

import com.harsh.scheduler.model.Job;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Executor;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerWorkerService {

    private final JobService jobService;

    @Qualifier("jobWorkerExecutor")
    private final Executor jobWorkerExecutor;

    @Value("${scheduler.worker.batch-size}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${scheduler.poll-interval-ms}")
    public void pollAndDispatchJobs() {
        List<Job> claimedJobs = jobService.claimDueJobs(batchSize);
        if (claimedJobs.isEmpty()) {
            return;
        }

        for (Job job : claimedJobs) {
            jobWorkerExecutor.execute(() -> executeJob(job));
        }
    }

    private void executeJob(Job job) {
        try {
            log.info("Executing job id={}, type={}, attempt={}/{}",
                    job.getId(), job.getTaskType(), job.getRetryCount() + 1, job.getMaxRetries());

            if (job.getPayload() != null && job.getPayload().contains("\"fail\":true")) {
                throw new RuntimeException("Simulated task execution failure for job " + job.getId());
            }

            Thread.sleep(500);
            jobService.markCompleted(job.getId());
            log.info("Completed job id={}", job.getId());
        } catch (Exception ex) {
            log.warn("Job id={} failed: {}", job.getId(), ex.getMessage());
            jobService.handleFailure(job.getId(), ex.getMessage());
        }
    }
}
