package com.CodingShuttle.JobService.Controller;

import com.CodingShuttle.JobService.Dto.JobApplicationDetailDto;
import com.CodingShuttle.JobService.Dto.JobApplicationDto;
import com.CodingShuttle.JobService.Dto.JobApplicationRequestDto;
import com.CodingShuttle.JobService.Dto.ApplicationStatusUpdateRequestDto;
import com.CodingShuttle.JobService.Dto.PageResponse;
import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import com.CodingShuttle.JobService.Security.JwtAuthFilter;
import com.CodingShuttle.JobService.Service.JobApplicationService;
import com.CodingShuttle.JobService.Service.PageRequestBuilder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/application")
@RequiredArgsConstructor
@Validated
public class JobApplicationController {
    private final JobApplicationService jobApplicationService;

    @PostMapping("/jobs/{jobId}")
    public ResponseEntity<JobApplicationDetailDto> apply(
            @PathVariable Long jobId,
            @Valid @RequestBody(required = false) JobApplicationRequestDto request,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE) Long callerId){
        JobApplicationDetailDto created = jobApplicationService.apply(jobId, request,callerId);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/my")
    public ResponseEntity<PageResponse<JobApplicationDto>> getMyApplications(
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE)
            @Positive(message = "User ID must be greater than 0.") Long callerId,
            @RequestParam(required = false)List<ApplicationStatus> status,
            @RequestParam(defaultValue = ""+ PageRequestBuilder.DEFAULT_PAGE)
            @Min(value = 0, message = "Page must be greater than or equal to 0.") int page,
            @RequestParam(defaultValue = ""+ PageRequestBuilder.DEFAULT_SIZE)
            @Min(value = 1, message = "Size must be at least 1.")
            @Max(value = PageRequestBuilder.MAX_SIZE, message = "Size must be at most " + PageRequestBuilder.MAX_SIZE + ".") int size){
         return ResponseEntity.ok(jobApplicationService.getMyApplications(callerId,status,page,size));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<JobApplicationDetailDto> getApplicationById(
            @PathVariable Long applicationId,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE) Long callerId){
        return ResponseEntity.ok(jobApplicationService.getApplicationById(applicationId, callerId));
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<PageResponse<JobApplicationDto>> getApplicationForJob(
            @PathVariable @Positive(message = "Job ID must be greater than 0.") Long jobId,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE)
            @Positive(message = "User ID must be greater than 0.") Long callerId,
            @RequestParam(defaultValue = "" + PageRequestBuilder.DEFAULT_PAGE)
            @Min(value = 0, message = "Page must be greater than or equal to 0.") int page,
            @RequestParam(defaultValue = "" + PageRequestBuilder.DEFAULT_SIZE)
            @Min(value = 1, message = "Size must be at least 1.")
            @Max(value = PageRequestBuilder.MAX_SIZE, message = "Size must be at most " + PageRequestBuilder.MAX_SIZE + ".") int size) {
        return ResponseEntity.ok(jobApplicationService.getApplicationsForJob(jobId, callerId, page, size));
    }
    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<JobApplicationDetailDto> updateStatus(
            @PathVariable @Positive(message = "Application ID must be greater than 0.") Long applicationId,
            @Valid @RequestBody ApplicationStatusUpdateRequestDto request,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE)
            @Positive(message = "User ID must be greater than 0.") Long callerId) {
        return ResponseEntity.ok(jobApplicationService.updateStatus(applicationId, request.getStatus(), callerId));
    }
    @PatchMapping("/{applicationId}/withdraw")
    public ResponseEntity<JobApplicationDetailDto> withdraw(
            @PathVariable @Positive(message = "Application ID must be greater than 0.") Long applicationId,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE)
            @Positive(message = "User ID must be greater than 0.") Long callerId){
        return ResponseEntity.ok(jobApplicationService.withdraw(applicationId, callerId));
    }
}
