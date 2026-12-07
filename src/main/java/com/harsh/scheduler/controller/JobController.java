package com.harsh.scheduler.controller;

import com.harsh.scheduler.dto.JobRequest;
import com.harsh.scheduler.model.Job;
import com.harsh.scheduler.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<Job> submitJob(@RequestBody JobRequest request) {
        Job created = jobService.submitJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Job>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        return jobService.getJobById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/dlq")
    public ResponseEntity<List<Job>> getDeadLetterJobs() {
        return ResponseEntity.ok(jobService.getDeadLetterJobs());
    }

    @PostMapping("/dlq/{id}/requeue")
    public ResponseEntity<Job> requeueDeadLetterJob(@PathVariable Long id) {
        return jobService.requeueDeadLetterJob(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
