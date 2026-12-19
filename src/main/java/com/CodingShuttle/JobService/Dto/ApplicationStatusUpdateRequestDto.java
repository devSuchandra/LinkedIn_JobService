package com.CodingShuttle.JobService.Dto;

import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationStatusUpdateRequestDto {
    @NotNull(message = "must be one of UNDER_REVIEW, SHORTLISTED, INTERVIEW, OFFERED, REJECTED")
    private ApplicationStatus status;
}
