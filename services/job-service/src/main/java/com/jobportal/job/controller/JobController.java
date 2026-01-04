package com.jobportal.job.controller;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.job.dto.request.CreateJobRequest;
import com.jobportal.job.dto.request.UpdateJobRequest;
import com.jobportal.job.dto.response.JobResponse;
import com.jobportal.job.service.JobService;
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
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Management", description = "Job posting and management APIs")
public class JobController {

    private final JobService jobService;

    @PostMapping
    @Operation(summary = "Create job (EMPLOYER)")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        JobResponse response = jobService.createJob(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Job created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job details (PUBLIC)")
    public ResponseEntity<ApiResponse<JobResponse>> getJob(@PathVariable UUID id) {
        JobResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update job (EMPLOYER - owner only)")
    public ResponseEntity<ApiResponse<JobResponse>> updateJob(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateJobRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        JobResponse response = jobService.updateJob(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Job updated successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete job (EMPLOYER - owner only)")
    public ResponseEntity<ApiResponse<Void>> deleteJob(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        jobService.deleteJob(id, userId);
        return ResponseEntity.ok(ApiResponse.success(null, "Job deleted successfully"));
    }

    @PatchMapping("/{id}/publish")
    @Operation(summary = "Publish job (EMPLOYER)")
    public ResponseEntity<ApiResponse<JobResponse>> publishJob(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        JobResponse response = jobService.publishJob(id, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Job published successfully"));
    }

    @PatchMapping("/{id}/close")
    @Operation(summary = "Close job (EMPLOYER)")
    public ResponseEntity<ApiResponse<JobResponse>> closeJob(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {
        JobResponse response = jobService.closeJob(id, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Job closed successfully"));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my posted jobs (EMPLOYER)")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getMyJobs(
            @RequestHeader("X-User-Id") UUID userId) {
        List<JobResponse> response = jobService.getMyJobs(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "Get all active jobs (PUBLIC)")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getAllActiveJobs() {
        List<JobResponse> response = jobService.getAllActiveJobs();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/internal/{id}/increment-applicants")
    @Operation(summary = "Increment applicant count (INTERNAL)")
    public ResponseEntity<ApiResponse<Void>> incrementApplicantCount(@PathVariable UUID id) {
        jobService.incrementApplicantCount(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/internal/{id}")
    @Operation(summary = "Get job (INTERNAL)")
    public ResponseEntity<ApiResponse<JobResponse>> getJobInternal(@PathVariable UUID id) {
        JobResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
