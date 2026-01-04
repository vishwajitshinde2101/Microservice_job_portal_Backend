package com.jobportal.application.service.impl;

import com.jobportal.application.dto.request.ApplyJobRequest;
import com.jobportal.application.dto.request.UpdateStatusRequest;
import com.jobportal.application.dto.response.ApplicationResponse;
import com.jobportal.application.entity.Application;
import com.jobportal.application.entity.ApplicationStatusHistory;
import com.jobportal.application.kafka.producer.ApplicationEventProducer;
import com.jobportal.application.repository.ApplicationRepository;
import com.jobportal.application.repository.ApplicationStatusHistoryRepository;
import com.jobportal.application.service.ApplicationService;
import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.ResourceNotFoundException;
import com.jobportal.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final ApplicationEventProducer eventProducer;

    @Override
    @Transactional
    public ApplicationResponse applyForJob(ApplyJobRequest request, UUID userId) {
        if (applicationRepository.existsByJobIdAndApplicantUserId(request.getJobId(), userId)) {
            throw new BadRequestException("Already applied for this job");
        }

        Application application = Application.builder()
                .jobId(request.getJobId())
                .applicantUserId(userId)
                .resumeId(request.getResumeId())
                .coverLetter(request.getCoverLetter())
                .build();

        application = applicationRepository.save(application);
        eventProducer.publishApplicationSubmitted(application);

        return mapToResponse(application);
    }

    @Override
    public List<ApplicationResponse> getMyApplications(UUID userId) {
        return applicationRepository.findByApplicantUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApplicationResponse getApplicationById(UUID id, UUID userId) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return mapToResponse(application);
    }

    @Override
    @Transactional
    public ApplicationResponse withdrawApplication(UUID id, UUID userId) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        if (!application.getApplicantUserId().equals(userId)) {
            throw new UnauthorizedException("Access denied");
        }

        if (application.getStatus() == Application.ApplicationStatus.WITHDRAWN) {
            throw new BadRequestException("Application already withdrawn");
        }

        Application.ApplicationStatus oldStatus = application.getStatus();
        application.setStatus(Application.ApplicationStatus.WITHDRAWN);
        application = applicationRepository.save(application);

        saveHistory(application.getId(), oldStatus, application.getStatus(), userId, "Withdrawn by applicant");
        eventProducer.publishApplicationStatusChanged(application, oldStatus);

        return mapToResponse(application);
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(UUID id, UpdateStatusRequest request, UUID userId) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        Application.ApplicationStatus oldStatus = application.getStatus();
        application.setStatus(request.getStatus());
        application = applicationRepository.save(application);

        saveHistory(application.getId(), oldStatus, application.getStatus(), userId, request.getNotes());
        eventProducer.publishApplicationStatusChanged(application, oldStatus);

        return mapToResponse(application);
    }

    @Override
    public List<ApplicationResponse> getApplicationsForJob(UUID jobId, UUID userId) {
        return applicationRepository.findByJobId(jobId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void saveHistory(UUID applicationId, Application.ApplicationStatus oldStatus, 
                            Application.ApplicationStatus newStatus, UUID changedBy, String notes) {
        ApplicationStatusHistory history = ApplicationStatusHistory.builder()
                .applicationId(applicationId)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .changedByUserId(changedBy)
                .notes(notes)
                .build();
        historyRepository.save(history);
    }

    private ApplicationResponse mapToResponse(Application application) {
        return ApplicationResponse.builder()
                .id(application.getId())
                .jobId(application.getJobId())
                .applicantUserId(application.getApplicantUserId())
                .resumeId(application.getResumeId())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus())
                .appliedAt(application.getAppliedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
