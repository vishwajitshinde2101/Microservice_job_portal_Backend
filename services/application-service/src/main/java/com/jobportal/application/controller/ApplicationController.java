package com.jobportal.application.controller;

import com.jobportal.application.dto.request.ApplyJobRequest;
import com.jobportal.application.dto.request.UpdateStatusRequest;
import com.jobportal.application.dto.response.ApplicationResponse;
import com.jobportal.application.service.ApplicationService;
import com.jobportal.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Application Management", description = "Job application APIs")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @Operation(summary = "Apply for job (JOBSEEKER)")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyForJob(
            @Valid @RequestBody ApplyJobRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        ApplicationResponse response = applicationService.applyForJob(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Application submitted successfully"));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my applications (JOBSEEKER)")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> getMyApplications(
            @RequestHeader("X-User-Id") UUID userId) {
        List<ApplicationResponse> response = applicationService.getMyApplications(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application details")
    public ResponseEntity<ApiResponse<ApplicationResponse>> getApplication(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        ApplicationResponse response = applicationService.getApplicationById(id, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PatchMapping("/{id}/withdraw")
    @Operation(summary = "Withdraw application (JOBSEEKER)")
    public ResponseEntity<ApiResponse<ApplicationResponse>> withdrawApplication(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        ApplicationResponse response = applicationService.withdrawApplication(id, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Application withdrawn"));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update application status (EMPLOYER)")
    public ResponseEntity<ApiResponse<ApplicationResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        ApplicationResponse response = applicationService.updateStatus(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Status updated"));
    }

    @GetMapping("/job/{jobId}")
    @Operation(summary = "Get applications for a job (EMPLOYER)")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> getApplicationsForJob(
            @PathVariable UUID jobId,
            @RequestHeader("X-User-Id") UUID userId) {
        List<ApplicationResponse> response = applicationService.getApplicationsForJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
