package com.jobportal.profile.controller;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.profile.dto.request.*;
import com.jobportal.profile.dto.response.ProfileResponse;
import com.jobportal.profile.entity.*;
import com.jobportal.profile.service.ProfileService;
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
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
@Tag(name = "Profile Management", description = "Job seeker profile APIs")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/me")
    @Operation(summary = "Create profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> createProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CreateProfileRequest request) {
        ProfileResponse response = profileService.createProfile(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Profile created successfully"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> getMyProfile(@RequestHeader("X-User-Id") UUID userId) {
        ProfileResponse response = profileService.getMyProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get profile by user ID")
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfileByUserId(@PathVariable UUID userId) {
        ProfileResponse response = profileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/me")
    @Operation(summary = "Update profile")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody CreateProfileRequest request) {
        ProfileResponse response = profileService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated successfully"));
    }

    @PostMapping("/me/experiences")
    @Operation(summary = "Add experience")
    public ResponseEntity<ApiResponse<Experience>> addExperience(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody AddExperienceRequest request) {
        Experience experience = profileService.addExperience(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(experience, "Experience added successfully"));
    }

    @PutMapping("/me/experiences/{id}")
    @Operation(summary = "Update experience")
    public ResponseEntity<ApiResponse<Experience>> updateExperience(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody AddExperienceRequest request) {
        Experience experience = profileService.updateExperience(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success(experience, "Experience updated successfully"));
    }

    @DeleteMapping("/me/experiences/{id}")
    @Operation(summary = "Delete experience")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {
        profileService.deleteExperience(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Experience deleted successfully"));
    }

    @GetMapping("/me/experiences")
    @Operation(summary = "Get my experiences")
    public ResponseEntity<ApiResponse<List<Experience>>> getExperiences(@RequestHeader("X-User-Id") UUID userId) {
        List<Experience> experiences = profileService.getExperiences(userId);
        return ResponseEntity.ok(ApiResponse.success(experiences));
    }

    @PostMapping("/me/educations")
    @Operation(summary = "Add education")
    public ResponseEntity<ApiResponse<Education>> addEducation(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody AddEducationRequest request) {
        Education education = profileService.addEducation(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(education, "Education added successfully"));
    }

    @PutMapping("/me/educations/{id}")
    @Operation(summary = "Update education")
    public ResponseEntity<ApiResponse<Education>> updateEducation(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody AddEducationRequest request) {
        Education education = profileService.updateEducation(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success(education, "Education updated successfully"));
    }

    @DeleteMapping("/me/educations/{id}")
    @Operation(summary = "Delete education")
    public ResponseEntity<ApiResponse<Void>> deleteEducation(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {
        profileService.deleteEducation(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Education deleted successfully"));
    }

    @GetMapping("/me/educations")
    @Operation(summary = "Get my educations")
    public ResponseEntity<ApiResponse<List<Education>>> getEducations(@RequestHeader("X-User-Id") UUID userId) {
        List<Education> educations = profileService.getEducations(userId);
        return ResponseEntity.ok(ApiResponse.success(educations));
    }

    @PostMapping("/me/skills")
    @Operation(summary = "Add skill")
    public ResponseEntity<ApiResponse<Skill>> addSkill(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody AddSkillRequest request) {
        Skill skill = profileService.addSkill(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(skill, "Skill added successfully"));
    }

    @DeleteMapping("/me/skills/{id}")
    @Operation(summary = "Delete skill")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {
        profileService.deleteSkill(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Skill deleted successfully"));
    }

    @GetMapping("/me/skills")
    @Operation(summary = "Get my skills")
    public ResponseEntity<ApiResponse<List<Skill>>> getSkills(@RequestHeader("X-User-Id") UUID userId) {
        List<Skill> skills = profileService.getSkills(userId);
        return ResponseEntity.ok(ApiResponse.success(skills));
    }

    @PostMapping("/me/certifications")
    @Operation(summary = "Add certification")
    public ResponseEntity<ApiResponse<Certification>> addCertification(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody AddCertificationRequest request) {
        Certification certification = profileService.addCertification(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(certification, "Certification added successfully"));
    }

    @PutMapping("/me/certifications/{id}")
    @Operation(summary = "Update certification")
    public ResponseEntity<ApiResponse<Certification>> updateCertification(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody AddCertificationRequest request) {
        Certification certification = profileService.updateCertification(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success(certification, "Certification updated successfully"));
    }

    @DeleteMapping("/me/certifications/{id}")
    @Operation(summary = "Delete certification")
    public ResponseEntity<ApiResponse<Void>> deleteCertification(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {
        profileService.deleteCertification(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Certification deleted successfully"));
    }

    @GetMapping("/me/certifications")
    @Operation(summary = "Get my certifications")
    public ResponseEntity<ApiResponse<List<Certification>>> getCertifications(@RequestHeader("X-User-Id") UUID userId) {
        List<Certification> certifications = profileService.getCertifications(userId);
        return ResponseEntity.ok(ApiResponse.success(certifications));
    }
}
