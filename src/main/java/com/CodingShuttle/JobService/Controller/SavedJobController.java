package com.CodingShuttle.JobService.Controller;

import com.CodingShuttle.JobService.Dto.JobDto;
import com.CodingShuttle.JobService.Dto.PageResponse;
import com.CodingShuttle.JobService.Security.JwtAuthFilter;
import com.CodingShuttle.JobService.Service.PageRequestBuilder;
import com.CodingShuttle.JobService.Service.SavedJobService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/saved-jobs")
@RequiredArgsConstructor
@Validated
public class SavedJobController {

    private final SavedJobService savedJobService;

    @PostMapping("/{jobId}")
    public ResponseEntity<Void> saveJob(
            @PathVariable @Positive(message = "Job ID must be greater than 0.") Long jobId,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE)
            @Positive(message = "User ID must be greater than 0.") Long callerId){

        savedJobService.saveJob(jobId, callerId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> unsaveJob(
            @PathVariable @Positive(message = "Job ID must be greater than 0.") Long jobId,
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE)
            @Positive(message = "User ID must be greater than 0.") Long callerId) {
        savedJobService.unsaveJob(jobId, callerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<JobDto>> getsavedJobs(
            @RequestAttribute(JwtAuthFilter.USER_ID_ATTRIBUTE) Long callerId,
            @RequestParam(defaultValue = "" + PageRequestBuilder.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "" + PageRequestBuilder.DEFAULT_SIZE) int size){
        return ResponseEntity.ok((savedJobService.getSavedJobs(callerId,page,size)));
    }


}
