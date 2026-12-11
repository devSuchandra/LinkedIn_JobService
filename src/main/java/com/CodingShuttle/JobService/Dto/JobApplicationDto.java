package com.CodingShuttle.JobService.Dto;

import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobApplicationDto {
    private Long id;
    private Long jobId;
    private Long applicatId;
    private ApplicationStatus applicationStatus;
    private String resumeUrl;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}
