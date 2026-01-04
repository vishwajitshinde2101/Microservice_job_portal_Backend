package com.jobportal.resume.service.impl;

import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.ResourceNotFoundException;
import com.jobportal.common.exception.UnauthorizedException;
import com.jobportal.resume.dto.response.ResumeResponse;
import com.jobportal.resume.entity.Resume;
import com.jobportal.resume.kafka.producer.ResumeEventProducer;
import com.jobportal.resume.repository.ResumeRepository;
import com.jobportal.resume.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeEventProducer resumeEventProducer;

    @Value("${resume.storage.path:/app/resumes/}")
    private String storageBasePath;

    @Override
    @Transactional
    public ResumeResponse uploadResume(MultipartFile file, UUID userId) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BadRequestException("Invalid file name");
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toUpperCase();
        Resume.FileType fileType;
        try {
            fileType = Resume.FileType.valueOf(extension);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unsupported file type. Only PDF, DOC, DOCX allowed");
        }

        try {
            Path userDir = Paths.get(storageBasePath, userId.toString());
            Files.createDirectories(userDir);

            String fileName = UUID.randomUUID() + "." + extension.toLowerCase();
            Path filePath = userDir.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            String parsedText = extractText(filePath.toFile(), fileType);

            Resume resume = Resume.builder()
                    .userId(userId)
                    .fileName(originalFilename)
                    .fileSize(file.getSize())
                    .fileType(fileType)
                    .storagePath(filePath.toString())
                    .parsedText(parsedText)
                    .build();

            resume = resumeRepository.save(resume);
            resumeEventProducer.publishResumeUploaded(resume);

            return mapToResponse(resume);
        } catch (Exception e) {
            log.error("Error uploading resume", e);
            throw new BadRequestException("Failed to upload resume: " + e.getMessage());
        }
    }

    @Override
    public List<ResumeResponse> getMyResumes(UUID userId) {
        return resumeRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Resource downloadResume(UUID id, UUID userId) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUserId().equals(userId)) {
            throw new UnauthorizedException("Access denied");
        }

        try {
            Path filePath = Paths.get(resume.getStoragePath());
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new ResourceNotFoundException("File not found");
        } catch (Exception e) {
            throw new BadRequestException("Failed to download resume");
        }
    }

    @Override
    @Transactional
    public void deleteResume(UUID id, UUID userId) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUserId().equals(userId)) {
            throw new UnauthorizedException("Access denied");
        }

        try {
            Files.deleteIfExists(Paths.get(resume.getStoragePath()));
        } catch (Exception e) {
            log.error("Failed to delete file", e);
        }

        resumeRepository.delete(resume);
    }

    @Override
    @Transactional
    public ResumeResponse markAsPrimary(UUID id, UUID userId) {
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUserId().equals(userId)) {
            throw new UnauthorizedException("Access denied");
        }

        resumeRepository.findByUserIdAndIsPrimary(userId, true)
                .ifPresent(r -> {
                    r.setIsPrimary(false);
                    resumeRepository.save(r);
                });

        resume.setIsPrimary(true);
        resume = resumeRepository.save(resume);

        return mapToResponse(resume);
    }

    private String extractText(File file, Resume.FileType fileType) {
        try {
            if (fileType == Resume.FileType.PDF) {
                try (PDDocument document = PDDocument.load(file)) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    return stripper.getText(document);
                }
            }
            return "Text extraction not implemented for " + fileType;
        } catch (Exception e) {
            log.error("Failed to extract text from resume", e);
            return "";
        }
    }

    private ResumeResponse mapToResponse(Resume resume) {
        return ResumeResponse.builder()
                .id(resume.getId())
                .userId(resume.getUserId())
                .fileName(resume.getFileName())
                .fileSize(resume.getFileSize())
                .fileType(resume.getFileType())
                .isPrimary(resume.getIsPrimary())
                .uploadedAt(resume.getUploadedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }
}
