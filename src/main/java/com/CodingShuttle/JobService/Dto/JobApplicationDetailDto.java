package com.CodingShuttle.JobService.Dto;

import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class JobApplicationDetailDto {

    private Long id;
    private Long jobId;
    private Long applicantId;
    private ApplicationStatus applicationStatus;
    private String resumeUrl;
    private String coverLetter;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
    private List<StatusHistoryDto> statusHistory;

}
