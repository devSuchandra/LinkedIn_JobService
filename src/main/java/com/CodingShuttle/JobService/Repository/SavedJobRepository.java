package com.CodingShuttle.JobService.Repository;

import com.CodingShuttle.JobService.Entity.Job;
import com.CodingShuttle.JobService.Entity.SavedJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    Optional<SavedJob> findByUserIdAndJobId(Long userId, Long jobId);
    boolean existsByUserIdAndJobId(Long userId, Long jobId);
    long countByUserId(Long userId);

    @Query(value = """
            SELECT j
            FROM SavedJob s
            JOIN Job j on j.id = s.jobId
            WHERE s.userId = :callerId
            order by s.createdAt desc, s.jobId desc""",
            countQuery = """
                            select count(j) from SavedJob s
                            join Job j on j.id = s.jobId
                            where s.userId = :userId
                            """)
    Page<Job> findSavedJobsOfUser(@Param("callerId")Long callerId, Pageable pageable);
}
