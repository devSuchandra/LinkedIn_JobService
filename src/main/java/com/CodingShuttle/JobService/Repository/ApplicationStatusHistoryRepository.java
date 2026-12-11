package com.CodingShuttle.JobService.Repository;

import com.CodingShuttle.JobService.Entity.ApplicationStatusHistory;
import org.apache.catalina.LifecycleState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, Long> {
    List<ApplicationStatusHistory> findByJobApplicationIdOrderByChangedAtAscIdAsc(Long jobApplicationId);
}
