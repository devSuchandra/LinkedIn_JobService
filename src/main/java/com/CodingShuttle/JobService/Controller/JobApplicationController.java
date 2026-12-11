package com.CodingShuttle.JobService.Controller;

import com.CodingShuttle.JobService.Dto.JobApplicationDetailDto;
import com.CodingShuttle.JobService.Dto.JobApplicationDto;
import com.CodingShuttle.JobService.Dto.JobApplicationRequestDto;
import com.CodingShuttle.JobService.Dto.PageResponse;
import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import com.CodingShuttle.JobService.Security.JwtAuthFilter;
import com.CodingShuttle.JobService.Service.JobApplicationService;
import com.CodingShuttle.JobService.Service.PageRequestBuilder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/application")
@RequiredArgsConstructor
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

    public ResponseEntity<PageResponse<JobApplicationDto>> getMyApplications(
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE) Long callerId,
            @RequestParam(required = false)List<ApplicationStatus> status,
            @RequestParam(defaultValue = ""+ PageRequestBuilder.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = ""+ PageRequestBuilder.DEFAULT_SIZE) int size){
         return ResponseEntity.ok(jobApplicationService.getMyApplications(callerId,status,page,size));
    }

}
