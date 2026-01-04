package com.jobportal.application.service;

import com.jobportal.application.dto.request.ApplyJobRequest;
import com.jobportal.application.dto.request.UpdateStatusRequest;
import com.jobportal.application.dto.response.ApplicationResponse;

import java.util.List;
import java.util.UUID;

public interface ApplicationService {
    ApplicationResponse applyForJob(ApplyJobRequest request, UUID userId);
    List<ApplicationResponse> getMyApplications(UUID userId);
    ApplicationResponse getApplicationById(UUID id, UUID userId);
    ApplicationResponse withdrawApplication(UUID id, UUID userId);
    ApplicationResponse updateStatus(UUID id, UpdateStatusRequest request, UUID userId);
    List<ApplicationResponse> getApplicationsForJob(UUID jobId, UUID userId);
}
