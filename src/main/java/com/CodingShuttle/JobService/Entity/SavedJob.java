package com.CodingShuttle.JobService.Entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "saved_jobs",
               uniqueConstraints = @UniqueConstraint(
                       name = "uk_saved_jobs_user_job",
                       columnNames = {"user_id", "job_id"}),
             indexes = @Index(name = "idx_saved_jobs_user", columnList = "user_id"))
public class SavedJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Positive
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @NotNull
    @Positive
    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
