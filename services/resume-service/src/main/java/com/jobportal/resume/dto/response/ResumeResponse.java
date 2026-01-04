package com.jobportal.resume.dto.response;

import com.jobportal.resume.entity.Resume;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeResponse {
    private UUID id;
    private UUID userId;
    private String fileName;
    private Long fileSize;
    private Resume.FileType fileType;
    private Boolean isPrimary;
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;
}
