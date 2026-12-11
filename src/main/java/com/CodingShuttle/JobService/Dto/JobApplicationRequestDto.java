package com.CodingShuttle.JobService.Dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobApplicationRequestDto {
    @Size(max = 2048, message = "must be at most 2048 characters")
    @Pattern(regexp = "^(https?://).+",
            message = "must start with http:// or https://")
    private String resumeUrl;

    @Size(max = 5000, message = "must be at most 5000 characters")
    private String coverLetter;
}
