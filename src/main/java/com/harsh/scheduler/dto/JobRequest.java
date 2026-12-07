package com.harsh.scheduler.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JobRequest {
    private String idempotencyKey;
    private String taskType;
    private String payload;
    private Integer priority = 5;
    private Integer maxRetries = 3;
    private LocalDateTime scheduledAt;
}
