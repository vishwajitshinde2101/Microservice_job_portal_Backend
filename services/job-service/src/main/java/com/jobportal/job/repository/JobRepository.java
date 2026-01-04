package com.jobportal.job.repository;

import com.jobportal.job.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<Job, UUID> {
    List<Job> findByPostedByUserId(UUID userId);
    List<Job> findByCompanyId(UUID companyId);
    List<Job> findByStatus(Job.JobStatus status);
    List<Job> findByStatusAndExpiresAtBefore(Job.JobStatus status, LocalDateTime dateTime);
}
