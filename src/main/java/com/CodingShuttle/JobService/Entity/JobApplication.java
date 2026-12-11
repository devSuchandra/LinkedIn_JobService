package com.CodingShuttle.JobService.Entity;

import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "job_application",
       uniqueConstraints = @UniqueConstraint(
               name = "uk_job_application_job_application",
               columnNames = {"job_id", "application_id"}),
        indexes = {
                   @Index(name = "idx_job_applications_applicant", columnList = "applicant_id"),
                   @Index(name = "idx_job_applications_job", columnList = "job_id")
        })
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus applicationStatus = ApplicationStatus.APPLIED;

    @Column(length = 2048)
    private String resumeUrl;

    @Column(length = 5000)
    private String coverLetter;

    @CreationTimestamp
    private LocalDateTime appliedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    //Optimistic lock, so two concurrent status transitions cannot both win.
    @Version
    private Long version;
}
