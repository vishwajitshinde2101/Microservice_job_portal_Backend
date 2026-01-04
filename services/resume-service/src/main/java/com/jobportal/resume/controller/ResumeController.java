package com.jobportal.resume.controller;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.resume.dto.response.ResumeResponse;
import com.jobportal.resume.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@Tag(name = "Resume Management", description = "Resume upload and management APIs")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload resume (JOBSEEKER)")
    public ResponseEntity<ApiResponse<ResumeResponse>> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") UUID userId) {
        ResumeResponse response = resumeService.uploadResume(file, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Resume uploaded successfully"));
    }

    @GetMapping
    @Operation(summary = "List my resumes (JOBSEEKER)")
    public ResponseEntity<ApiResponse<List<ResumeResponse>>> getMyResumes(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ResumeResponse> response = resumeService.getMyResumes(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Download resume (JOBSEEKER/EMPLOYER)")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        Resource resource = resumeService.downloadResume(id, userId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete resume (JOBSEEKER)")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        resumeService.deleteResume(id, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Resume deleted successfully"));
    }

    @PatchMapping("/{id}/primary")
    @Operation(summary = "Mark as primary (JOBSEEKER)")
    public ResponseEntity<ApiResponse<ResumeResponse>> markAsPrimary(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        ResumeResponse response = resumeService.markAsPrimary(id, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Resume marked as primary"));
    }

    @GetMapping("/internal/{id}")
    @Operation(summary = "Get resume (INTERNAL)")
    public ResponseEntity<ApiResponse<ResumeResponse>> getResumeInternal(@PathVariable UUID id) {
        // Implementation for internal use
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
