package com.CodingShuttle.JobService.Service;

import com.CodingShuttle.JobService.Dto.*;
import com.CodingShuttle.JobService.Entity.ApplicationStatusHistory;
import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import com.CodingShuttle.JobService.Entity.Job;
import com.CodingShuttle.JobService.Entity.JobApplication;
import com.CodingShuttle.JobService.Exception.BadRequestException;
import com.CodingShuttle.JobService.Exception.ResourceNotFoundException;
import com.CodingShuttle.JobService.Repository.ApplicationStatusHistoryRepository;
import com.CodingShuttle.JobService.Repository.JobApplicationRepository;
import com.CodingShuttle.JobService.Repository.JobRepository;
import jakarta.ws.rs.ForbiddenException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobApplicationService {
    private final JobApplicationRepository jobApplicationRepository;
    private final ApplicationStatusHistoryRepository statusHistoryRepository;
    private final JobRepository jobRepository;
    private final ModelMapper modelMapper;

    public JobApplicationDetailDto apply(Long jobId, JobApplicationRequestDto request, Long callerId){
        if (jobId == null || jobId <= 0) {
            throw new BadRequestException("Job ID must be greater than 0.");
        }
        if (callerId == null || callerId <= 0) {
            throw new BadRequestException("User ID must be greater than 0.");
        }
        Job job = requireJob(jobId);
        LocalDateTime now = LocalDateTime.now();

        if (job.getRecruiterId().equals(callerId)){
            throw new BadRequestException("You can not apply to a job you posted");
        }
        if(!job.isAcceptingApplications(now)){
            throw new BadRequestException("This job is no longer accepting applications");
        }
        boolean alreadyApplied;
        try {
            alreadyApplied = jobApplicationRepository.existsByJobIdAndApplicantId(jobId, callerId);
        } catch (DataAccessException ex) {
            log.error("Failed to check existing application for user {} on job {}", callerId, jobId, ex);
            throw ex;
        }
        if(alreadyApplied){
            throw new BadRequestException("You have already applied to this job.");
        }
        JobApplication application = new JobApplication();
        application.setJobId(jobId);
        application.setApplicantId(callerId);
        application.setApplicationStatus(ApplicationStatus.APPLIED);
        application.setResumeUrl(blankToNull(request == null ? null : request.getResumeUrl()));
        application.setCoverLetter(blankToNull(request == null ? null : request.getCoverLetter()));

        JobApplication saved;
        try{
            saved = jobApplicationRepository.saveAndFlush(application);
        }catch (DataIntegrityViolationException ex){
            throw new BadRequestException("You have already applied to this job.");
        } catch (DataAccessException ex) {
            log.error("Failed to save application for user {} on job {}", callerId, jobId, ex);
            throw ex;
        }
        recordStatusChange(saved.getId(), null, ApplicationStatus.APPLIED, callerId,saved.getAppliedAt() != null ? saved.getAppliedAt() : now);

        log.info("User {} applied to job {} (application {})", callerId, jobId, saved.getId());
        return toDetailDto(saved);
    }

    @Transactional
    public PageResponse<JobApplicationDto> getMyApplications(Long callerId,
                                                             List<ApplicationStatus> statuses,
                                                             int page,
                                                             int size){
        if (callerId == null || callerId <= 0) {
            throw new BadRequestException("User ID must be greater than 0.");
        }
        PageRequest pageRequest = PageRequestBuilder.of(page, size,
                Sort.by(Sort.Order.desc("appliedAt"),Sort.Order.desc("id")));
        Page<JobApplication> applications;
        try {
            applications = (statuses == null || statuses.isEmpty())
                    ? jobApplicationRepository.findByApplicantId(callerId, pageRequest)
                    : jobApplicationRepository.findByApplicantIdAndApplicationStatusIn(callerId, statuses, pageRequest);
        } catch (DataAccessException ex) {
            log.error("Failed to load applications for user {}", callerId, ex);
            throw ex;
        }
        return PageResponse.of(applications, this::toSummaryDto);
    }

    @Transactional(readOnly = true)
    public JobApplicationDetailDto getApplicationById(Long applicationId, Long callerId){
        JobApplication application = requireApplication(applicationId);
        Job job = requireJob(application.getJobId());
        boolean isApplicant = application.getApplicantId().equals(callerId);
        boolean isOwingRecruiter = job.getRecruiterId().equals(callerId);

        if(!isApplicant && !isOwingRecruiter){
            throw new ForbiddenException("You are not allowed to view this application.");
        }
        return toDetailDto(application);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobApplicationDto> getApplicationsForJob(Long jobId, Long callerId, int page, int size){
        Job job = requireJob(jobId);
        if(!job.getRecruiterId().equals(callerId)){
            throw new ForbiddenException("You are not allowed to view applications for this job.");
        }
        PageRequest pageRequest = PageRequestBuilder.of(page, size,
                Sort.by(Sort.Order.desc("appliedAt"),Sort.Order.desc("id")));
        Page<JobApplication> applications;
        try {
            applications = jobApplicationRepository.findByJobId(jobId, pageRequest);
        } catch (DataAccessException ex) {
            log.error("Failed to load applications for job {}", jobId, ex);
            throw ex;
        }
        return PageResponse.of(applications, this::toSummaryDto);
    }

    @Transactional
    public JobApplicationDetailDto updateStatus(Long applicationId,
                                                ApplicationStatus newStatus,
                                                Long callerId){
        if (applicationId == null || applicationId <= 0) {
            throw new BadRequestException("Application ID must be greater than 0.");
        }
        if (newStatus == null) {
            throw new BadRequestException("Status must not be null.");
        }
        if (callerId == null || callerId <= 0) {
            throw new BadRequestException("User ID must be greater than 0.");
        }
        JobApplication application = requireApplication(applicationId);
        Job job = requireJob(application.getJobId());
        if(!job.getRecruiterId().equals(callerId)){
            throw new ForbiddenException("You are not allowed to update the status of this application.");
        }
        if(!newStatus.isRecruiterAssignable()){
            throw new BadRequestException("Invalid status. Only UNDER_REVIEW, SHORTLISTED, INTERVIEW, OFFERED, REJECTED can be assigned by recruiter.");
        }
        return transitionTo(application, newStatus, callerId);
    }

    @Transactional
    public JobApplicationDetailDto withdraw(Long applicationId, Long callerId) {
        if (applicationId == null || applicationId <= 0) {
            throw new BadRequestException("Application ID must be greater than 0.");
        }
        if (callerId == null || callerId <= 0) {
            throw new BadRequestException("User ID must be greater than 0.");
        }
        JobApplication application = requireApplication(applicationId);

        if(!application.getApplicantId().equals(callerId)){
            throw new ForbiddenException("You are not allowed to withdraw this application.");
        }
        return transitionTo(application, ApplicationStatus.WITHDRAWN, callerId);
    }

    private JobApplicationDetailDto transitionTo(JobApplication application,
                                                 ApplicationStatus newStatus,
                                                 Long callerId){
        ApplicationStatus currentStatus = application.getApplicationStatus();
        if (currentStatus.isTerminal()){
            throw new BadRequestException("This application is already" + currentStatus + "and cannot change");
        }
        if(currentStatus == newStatus){
            throw new BadRequestException("The application is already" + newStatus + ".");
        }
        application.setApplicationStatus(newStatus);

        JobApplication saved;
        try {
            saved = jobApplicationRepository.saveAndFlush(application);
        } catch (DataAccessException ex) {
            log.error("Failed to update status for application {}", application.getId(), ex);
            throw ex;
        }

        LocalDateTime changedAt = saved.getUpdatedAt() != null ? saved.getUpdatedAt() : LocalDateTime.now();
        recordStatusChange(saved.getId(), currentStatus, newStatus,callerId, changedAt);

        log.info("Application {} moved {} -> {} by user {}",saved.getId(), currentStatus, newStatus, callerId);
        return toDetailDto(saved);
    }


    private JobApplication requireApplication(Long applicationId){
        try {
            return jobApplicationRepository.findById(applicationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));
        } catch (DataAccessException ex) {
            log.error("Failed to retrieve application with ID: {}", applicationId, ex);
            throw ex;
        }
    }

    private JobApplicationDto toSummaryDto(JobApplication application){
        return modelMapper.map(application, JobApplicationDto.class);
    }

    private static String blankToNull(String value) {
        if(value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
    private Job requireJob(Long jobId){
        try {
            return jobRepository.findById(jobId)
                    .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        } catch (DataAccessException ex) {
            log.error("Failed to retrieve job with ID: {}", jobId, ex);
            throw ex;
        }
    }
    private void recordStatusChange(Long applicationId,
                                    ApplicationStatus previousStatus,
                                    ApplicationStatus newStatus,
                                    Long changedByUserId,
                                    LocalDateTime changedAt){
        ApplicationStatusHistory history = new ApplicationStatusHistory();
        history.setJobApplicationId(applicationId);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedAt(changedAt);
        try {
            statusHistoryRepository.save(history);
        } catch (DataAccessException ex) {
            log.error("Failed to record status change for application {}", applicationId, ex);
            throw ex;
        }
    }
    private JobApplicationDetailDto toDetailDto(JobApplication application){
        JobApplicationDetailDto dto = modelMapper.map(application,JobApplicationDetailDto.class);
        List<StatusHistoryDto> history;
        try {
            history = statusHistoryRepository
                    .findByJobApplicationIdOrderByChangedAtAscIdAsc(application.getId())
                    .stream()
                    .map(entry -> modelMapper.map(entry, StatusHistoryDto.class))
                    .toList();
        } catch (DataAccessException ex) {
            log.error("Failed to load status history for application {}", application.getId(), ex);
            throw ex;
        }

        dto.setStatusHistory(history);
        return dto;
    }
}
