package com.CodingShuttle.JobService.Dto;

import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StatusHistoryDto {
    private Long id;
    private ApplicationStatus previousStatus;
    private ApplicationStatus newStatus;
    private Long changedByUserId;
    private LocalDateTime changedAt;
}
