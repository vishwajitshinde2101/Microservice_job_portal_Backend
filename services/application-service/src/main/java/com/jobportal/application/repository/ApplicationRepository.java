package com.jobportal.application.repository;

import com.jobportal.application.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    List<Application> findByApplicantUserId(UUID applicantUserId);
    List<Application> findByJobId(UUID jobId);
    Optional<Application> findByJobIdAndApplicantUserId(UUID jobId, UUID applicantUserId);
    boolean existsByJobIdAndApplicantUserId(UUID jobId, UUID applicantUserId);
}
