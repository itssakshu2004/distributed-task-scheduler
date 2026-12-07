package com.harsh.scheduler.repository;

import com.harsh.scheduler.model.Job;
import com.harsh.scheduler.model.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    Optional<Job> findByIdempotencyKey(String idempotencyKey);

    List<Job> findByStatus(JobStatus status);

    @Query(value = """
            SELECT * FROM jobs
            WHERE status = :status
              AND next_run_at <= :now
            ORDER BY priority DESC, next_run_at ASC, id ASC
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Job> claimDueJobsWithSkipLocked(
            @Param("status") String status,
            @Param("now") LocalDateTime now,
            @Param("batchSize") int batchSize
    );
}
