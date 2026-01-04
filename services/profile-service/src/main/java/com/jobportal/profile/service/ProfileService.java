package com.jobportal.profile.service;

import com.jobportal.profile.dto.request.*;
import com.jobportal.profile.dto.response.ProfileResponse;
import com.jobportal.profile.entity.*;

import java.util.List;
import java.util.UUID;

public interface ProfileService {
    ProfileResponse createProfile(UUID userId, CreateProfileRequest request);
    ProfileResponse getMyProfile(UUID userId);
    ProfileResponse getProfileByUserId(UUID userId);
    ProfileResponse updateProfile(UUID userId, CreateProfileRequest request);

    Experience addExperience(UUID userId, AddExperienceRequest request);
    Experience updateExperience(UUID userId, UUID experienceId, AddExperienceRequest request);
    void deleteExperience(UUID userId, UUID experienceId);
    List<Experience> getExperiences(UUID userId);

    Education addEducation(UUID userId, AddEducationRequest request);
    Education updateEducation(UUID userId, UUID educationId, AddEducationRequest request);
    void deleteEducation(UUID userId, UUID educationId);
    List<Education> getEducations(UUID userId);

    Skill addSkill(UUID userId, AddSkillRequest request);
    void deleteSkill(UUID userId, UUID skillId);
    List<Skill> getSkills(UUID userId);

    Certification addCertification(UUID userId, AddCertificationRequest request);
    Certification updateCertification(UUID userId, UUID certificationId, AddCertificationRequest request);
    void deleteCertification(UUID userId, UUID certificationId);
    List<Certification> getCertifications(UUID userId);
}
