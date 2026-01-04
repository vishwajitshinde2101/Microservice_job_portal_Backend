package com.jobportal.resume.service;

import com.jobportal.resume.dto.response.ResumeResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ResumeService {
    ResumeResponse uploadResume(MultipartFile file, UUID userId);
    List<ResumeResponse> getMyResumes(UUID userId);
    Resource downloadResume(UUID id, UUID userId);
    void deleteResume(UUID id, UUID userId);
    ResumeResponse markAsPrimary(UUID id, UUID userId);
}
