package com.harsh.scheduler.service;

import com.harsh.scheduler.dto.JobRequest;
import com.harsh.scheduler.model.Job;
import com.harsh.scheduler.model.JobStatus;
import com.harsh.scheduler.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    @Transactional
    public Job submitJob(JobRequest request) {
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<Job> existing = jobRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Job job = Job.builder()
                .idempotencyKey(request.getIdempotencyKey())
                .taskType(request.getTaskType())
                .payload(request.getPayload())
                .status(JobStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : 5)
                .retryCount(0)
                .maxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 3)
                .nextRunAt(request.getScheduledAt() != null ? request.getScheduledAt() : LocalDateTime.now())
                .build();

        return jobRepository.save(job);
    }

    @Transactional
    public List<Job> claimDueJobs(int batchSize) {
        List<Job> dueJobs = jobRepository.claimDueJobsWithSkipLocked(
                JobStatus.PENDING.name(),
                LocalDateTime.now(),
                batchSize
        );
        for (Job job : dueJobs) {
            job.setStatus(JobStatus.RUNNING);
        }
        return jobRepository.saveAll(dueJobs);
    }

    @Transactional
    public void markCompleted(Long jobId) {
        jobRepository.findById(jobId).ifPresent(job -> {
            job.setStatus(JobStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            job.setLastErrorMessage(null);
            jobRepository.save(job);
        });
    }

    @Transactional
    public void handleFailure(Long jobId, String errorMessage) {
        jobRepository.findById(jobId).ifPresent(job -> {
            int nextRetry = job.getRetryCount() + 1;
            job.setRetryCount(nextRetry);
            job.setLastErrorMessage(errorMessage);

            if (nextRetry >= job.getMaxRetries()) {
                job.setStatus(JobStatus.DEAD_LETTER);
            } else {
                long backoffSeconds = (long) Math.pow(2, nextRetry);
                job.setStatus(JobStatus.PENDING);
                job.setNextRunAt(LocalDateTime.now().plusSeconds(backoffSeconds));
            }
            jobRepository.save(job);
        });
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public Optional<Job> getJobById(Long id) {
        return jobRepository.findById(id);
    }

    public List<Job> getDeadLetterJobs() {
        return jobRepository.findByStatus(JobStatus.DEAD_LETTER);
    }

    @Transactional
    public Optional<Job> requeueDeadLetterJob(Long id) {
        return jobRepository.findById(id).map(job -> {
            job.setStatus(JobStatus.PENDING);
            job.setRetryCount(0);
            job.setNextRunAt(LocalDateTime.now());
            job.setLastErrorMessage(null);
            return jobRepository.save(job);
        });
    }
}
