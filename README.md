# Distributed Task Scheduler & Job Queue Engine

A fault-tolerant background job scheduler and queue engine built with **Java 17**, **Spring Boot**, **Spring Data JPA**, and **MySQL**[span_2](start_span)[span_2](end_span).

## Key Features
- **Database-Backed Locking (`FOR UPDATE SKIP LOCKED`):** Safely claims batches of due jobs across concurrent threads without race conditions or duplicate execution[span_3](start_span)[span_3](end_span)[span_4](start_span)[span_4](end_span).
- **Priority & Delayed Scheduling:** Orders pending jobs by priority (`DESC`) and scheduled execution time (`ASC`)[span_5](start_span)[span_5](end_span)[span_6](start_span)[span_6](end_span).
- **Idempotent Job Ingestion:** Deduplicates repeated submissions using unique `idempotencyKey` values[span_7](start_span)[span_7](end_span)[span_8](start_span)[span_8](end_span).
- **Exponential Backoff & Dead-Letter Queue (DLQ):** Retries failed tasks with `2^retryCount` second delays and routes exhausted jobs to `DEAD_LETTER` with a manual requeue endpoint[span_9](start_span)[span_9](end_span)[span_10](start_span)[span_10](end_span)[span_11](start_span)[span_11](end_span).
- **Configurable Worker Thread Pool:** Dispatches claimed jobs asynchronously via `ThreadPoolTaskExecutor`[span_12](start_span)[span_12](end_span)[span_13](start_span)[span_13](end_span)[span_14](start_span)[span_14](end_span).

## REST API Endpoints
- `POST /api/v1/jobs` — Submit a new scheduled or immediate job[span_15](start_span)[span_15](end_span)[span_16](start_span)[span_16](end_span)
- `GET /api/v1/jobs` — List all jobs[span_17](start_span)[span_17](end_span)[span_18](start_span)[span_18](end_span)
- `GET /api/v1/jobs/{id}` — Fetch job details by ID[span_19](start_span)[span_19](end_span)[span_20](start_span)[span_20](end_span)
- `GET /api/v1/jobs/dlq` — Inspect jobs in `DEAD_LETTER` state[span_21](start_span)[span_21](end_span)[span_22](start_span)[span_22](end_span)
- `POST /api/v1/jobs/dlq/{id}/requeue` — Reset and requeue a `DEAD_LETTER` job[span_23](start_span)[span_23](end_span)[span_24](start_span)[span_24](end_span)
