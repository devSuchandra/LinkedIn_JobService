package com.CodingShuttle.JobService.Service;

import com.CodingShuttle.JobService.Dto.JobDto;
import com.CodingShuttle.JobService.Dto.PageResponse;
import com.CodingShuttle.JobService.Entity.Job;
import com.CodingShuttle.JobService.Entity.SavedJob;
import com.CodingShuttle.JobService.Exception.BadRequestException;
import com.CodingShuttle.JobService.Exception.ResourceNotFoundException;
import com.CodingShuttle.JobService.Repository.JobRepository;
import com.CodingShuttle.JobService.Repository.SavedJobRepository;
import com.CodingShuttle.JobService.Security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;

@Service
@RequiredArgsConstructor
@Slf4j
public class SavedJobService {
    private static final long MAX_SAVED_JOBS_PER_USER = 500;

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public void saveJob(Long jobId, Long callerId){
        if (jobId == null || jobId <= 0) {
            throw new BadRequestException("Job ID must be greater than 0.");
        }
        if (callerId == null || callerId <= 0) {
            throw new BadRequestException("User ID must be greater than 0.");
        }

        boolean jobExists;
        try {
            jobExists = jobRepository.existsById(jobId);
        } catch (DataAccessException ex) {
            log.error("Failed to check whether job {} exists", jobId, ex);
            throw ex;
        }
        if(!jobExists){
            throw new ResourceNotFoundException("Job with ID " + jobId + " not found.");
        }

        long savedJobsCount;
        try {
            savedJobsCount = savedJobRepository.countByUserId(callerId);
        } catch (DataAccessException ex) {
            log.error("Failed to count saved jobs for user: {}", callerId, ex);
            throw ex;
        }
        if(savedJobsCount >= MAX_SAVED_JOBS_PER_USER){
            throw new BadRequestException("You have reached the maximum limit of saved jobs.");
        }

        boolean alreadySaved;
        try {
            alreadySaved = savedJobRepository.existsByUserIdAndJobId(callerId, jobId);
        } catch (DataAccessException ex) {
            log.error("Failed to check whether user {} saved job {}", callerId, jobId, ex);
            throw ex;
        }
        if(alreadySaved){
            throw new BadRequestException("This job is already saved.");
        }

        SavedJob savedJob = new SavedJob();
        savedJob.setUserId(callerId);
        savedJob.setJobId(jobId);

        try {
            savedJobRepository.saveAndFlush(savedJob);
        } catch (DataIntegrityViolationException ex) {
            log.error("Failed to save job with ID: {} for user: {}", jobId, callerId, ex);
            throw new BadRequestException("This job is already saved.");
        } catch (DataAccessException ex) {
            log.error("Failed to save job with ID: {} for user: {}", jobId, callerId, ex);
            throw ex;
        }
        log.info("User: {} saved job with ID: {}", callerId, jobId);
    }

    @Transactional
    public void unsaveJob(Long jobId, Long callerId) {
        if (jobId == null || jobId <= 0) {
            throw new BadRequestException("Job ID must be greater than 0.");
        }
        if (callerId == null || callerId <= 0) {
            throw new BadRequestException("User ID must be greater than 0.");
        }

        SavedJob savedJob;
        try {
            savedJob = savedJobRepository.findByUserIdAndJobId(callerId, jobId)
                    .orElseThrow(() -> new BadRequestException("This job is not saved"));
        } catch (DataAccessException ex) {
            log.error("Failed to find saved job {} for user {}", jobId, callerId, ex);
            throw ex;
        }

        try {
            savedJobRepository.delete(savedJob);
        } catch (DataAccessException ex) {
            log.error("Failed to unsave job {} for user {}", jobId, callerId, ex);
            throw ex;
        }
        log.info("User: {} unsaved job: {}", callerId, jobId);
    }

    @Transactional
    public PageResponse<JobDto> getSavedJobs(Long callerId, int page, int size) {
        PageRequest pageRequest = PageRequestBuilder.of(page, size);
        Page<Job> jobs = savedJobRepository.findSavedJobsOfUser(callerId,pageRequest);
        return PageResponse.of(jobs,job -> modelMapper.map(job,JobDto.class));
    }
}
