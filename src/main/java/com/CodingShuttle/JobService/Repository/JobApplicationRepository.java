package com.CodingShuttle.JobService.Repository;


import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import com.CodingShuttle.JobService.Entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);

    Page<JobApplication> findByApplicantId(Long applicantId, Pageable pageable);

    Page<JobApplication> findByApplicantIdAndApplicationStatusIn(Long applicantId, Collection<ApplicationStatus> statuses, Pageable pageable);

    Page<JobApplication> findByJobId(Long jobId, Pageable pageable);
}
