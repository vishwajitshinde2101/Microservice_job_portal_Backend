package com.jobportal.job.service;

import com.jobportal.job.dto.request.CreateJobRequest;
import com.jobportal.job.dto.request.UpdateJobRequest;
import com.jobportal.job.dto.response.JobResponse;

import java.util.List;
import java.util.UUID;

public interface JobService {
    JobResponse createJob(CreateJobRequest request, UUID userId);
    JobResponse getJobById(UUID id);
    JobResponse updateJob(UUID id, UpdateJobRequest request, UUID userId);
    void deleteJob(UUID id, UUID userId);
    JobResponse publishJob(UUID id, UUID userId);
    JobResponse closeJob(UUID id, UUID userId);
    List<JobResponse> getMyJobs(UUID userId);
    List<JobResponse> getAllActiveJobs();
    void incrementApplicantCount(UUID id);
    void expireOldJobs();
}
