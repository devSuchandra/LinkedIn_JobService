package com.CodingShuttle.JobService.Entity;

import com.CodingShuttle.JobService.Entity.Enum.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "application_status_history", indexes = {
        @Index(name = "idx_status_history_application", columnList = "job_application_id")
})
public class ApplicationStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "job_application_id", nullable = false)
    private Long jobApplicationId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ApplicationStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus newStatus;

    @Column(nullable = false)
    private Long changedByUserId;

    @Column(nullable = false)
    private LocalDateTime changedAt;

}
