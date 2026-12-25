package com.example.task_management_api.repository;

import com.example.task_management_api.model.EmailJob;
import com.example.task_management_api.model.EmailJobStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmailJobRepository extends JpaRepository<EmailJob, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select job from EmailJob job
            where job.status = :status
              and job.nextAttemptAt <= :now
              and (job.claimedUntil is null or job.claimedUntil < :now)
            order by job.nextAttemptAt asc, job.id asc
            """)
    List<EmailJob> findClaimableJobs(
            @Param("status") EmailJobStatus status,
            @Param("now") Instant now,
            Pageable pageable);

    List<EmailJob> findByStatusOrderByCreatedAtDesc(EmailJobStatus status);

    Optional<EmailJob> findByIdAndClaimToken(Long id, String claimToken);
}
