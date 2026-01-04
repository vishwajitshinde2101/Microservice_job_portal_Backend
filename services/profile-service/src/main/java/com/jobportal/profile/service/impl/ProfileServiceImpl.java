package com.jobportal.profile.service.impl;

import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.NotFoundException;
import com.jobportal.profile.dto.request.*;
import com.jobportal.profile.dto.response.ProfileResponse;
import com.jobportal.profile.entity.*;
import com.jobportal.profile.kafka.producer.ProfileEventProducer;
import com.jobportal.profile.repository.*;
import com.jobportal.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileServiceImpl implements ProfileService {

    private final JobSeekerProfileRepository profileRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;
    private final SkillRepository skillRepository;
    private final CertificationRepository certificationRepository;
    private final ProfileEventProducer profileEventProducer;

    @Override
    @Transactional
    public ProfileResponse createProfile(UUID userId, CreateProfileRequest request) {
        if (profileRepository.existsByUserId(userId)) {
            throw new BadRequestException("Profile already exists for this user");
        }

        JobSeekerProfile profile = JobSeekerProfile.builder()
                .userId(userId)
                .fullName(request.getFullName())
                .headline(request.getHeadline())
                .summary(request.getSummary())
                .currentLocation(request.getCurrentLocation())
                .preferredLocations(request.getPreferredLocations())
                .currentSalary(request.getCurrentSalary())
                .expectedSalary(request.getExpectedSalary())
                .noticePeriodDays(request.getNoticePeriodDays())
                .profileVisibility(request.getProfileVisibility())
                .build();

        profile = profileRepository.save(profile);
        profileEventProducer.publishProfileCreated(profile);

        return mapToProfileResponse(profile);
    }

    @Override
    public ProfileResponse getMyProfile(UUID userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        return mapToProfileResponse(profile);
    }

    @Override
    public ProfileResponse getProfileByUserId(UUID userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        return mapToProfileResponse(profile);
    }

    @Override
    @Transactional
    public ProfileResponse updateProfile(UUID userId, CreateProfileRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        profile.setFullName(request.getFullName());
        profile.setHeadline(request.getHeadline());
        profile.setSummary(request.getSummary());
        profile.setCurrentLocation(request.getCurrentLocation());
        profile.setPreferredLocations(request.getPreferredLocations());
        profile.setCurrentSalary(request.getCurrentSalary());
        profile.setExpectedSalary(request.getExpectedSalary());
        profile.setNoticePeriodDays(request.getNoticePeriodDays());
        if (request.getProfileVisibility() != null) {
            profile.setProfileVisibility(request.getProfileVisibility());
        }

        profile = profileRepository.save(profile);
        profileEventProducer.publishProfileUpdated(profile);

        return mapToProfileResponse(profile);
    }

    @Override
    @Transactional
    public Experience addExperience(UUID userId, AddExperienceRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Experience experience = Experience.builder()
                .profileId(profile.getId())
                .companyName(request.getCompanyName())
                .title(request.getTitle())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .currentlyWorking(request.getCurrentlyWorking() != null ? request.getCurrentlyWorking() : false)
                .description(request.getDescription())
                .build();

        return experienceRepository.save(experience);
    }

    @Override
    @Transactional
    public Experience updateExperience(UUID userId, UUID experienceId, AddExperienceRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Experience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new NotFoundException("Experience not found"));

        if (!experience.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Experience does not belong to this profile");
        }

        experience.setCompanyName(request.getCompanyName());
        experience.setTitle(request.getTitle());
        experience.setStartDate(request.getStartDate());
        experience.setEndDate(request.getEndDate());
        experience.setCurrentlyWorking(request.getCurrentlyWorking() != null ? request.getCurrentlyWorking() : false);
        experience.setDescription(request.getDescription());

        return experienceRepository.save(experience);
    }

    @Override
    @Transactional
    public void deleteExperience(UUID userId, UUID experienceId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Experience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new NotFoundException("Experience not found"));

        if (!experience.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Experience does not belong to this profile");
        }

        experienceRepository.delete(experience);
    }

    @Override
    public List<Experience> getExperiences(UUID userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        return experienceRepository.findByProfileId(profile.getId());
    }

    @Override
    @Transactional
    public Education addEducation(UUID userId, AddEducationRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Education education = Education.builder()
                .profileId(profile.getId())
                .institution(request.getInstitution())
                .degree(request.getDegree())
                .fieldOfStudy(request.getFieldOfStudy())
                .startYear(request.getStartYear())
                .endYear(request.getEndYear())
                .grade(request.getGrade())
                .build();

        return educationRepository.save(education);
    }

    @Override
    @Transactional
    public Education updateEducation(UUID userId, UUID educationId, AddEducationRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new NotFoundException("Education not found"));

        if (!education.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Education does not belong to this profile");
        }

        education.setInstitution(request.getInstitution());
        education.setDegree(request.getDegree());
        education.setFieldOfStudy(request.getFieldOfStudy());
        education.setStartYear(request.getStartYear());
        education.setEndYear(request.getEndYear());
        education.setGrade(request.getGrade());

        return educationRepository.save(education);
    }

    @Override
    @Transactional
    public void deleteEducation(UUID userId, UUID educationId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Education education = educationRepository.findById(educationId)
                .orElseThrow(() -> new NotFoundException("Education not found"));

        if (!education.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Education does not belong to this profile");
        }

        educationRepository.delete(education);
    }

    @Override
    public List<Education> getEducations(UUID userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        return educationRepository.findByProfileId(profile.getId());
    }

    @Override
    @Transactional
    public Skill addSkill(UUID userId, AddSkillRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Skill skill = Skill.builder()
                .profileId(profile.getId())
                .skillName(request.getSkillName())
                .proficiencyLevel(request.getProficiencyLevel())
                .build();

        return skillRepository.save(skill);
    }

    @Override
    @Transactional
    public void deleteSkill(UUID userId, UUID skillId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new NotFoundException("Skill not found"));

        if (!skill.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Skill does not belong to this profile");
        }

        skillRepository.delete(skill);
    }

    @Override
    public List<Skill> getSkills(UUID userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        return skillRepository.findByProfileId(profile.getId());
    }

    @Override
    @Transactional
    public Certification addCertification(UUID userId, AddCertificationRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Certification certification = Certification.builder()
                .profileId(profile.getId())
                .name(request.getName())
                .issuingOrganization(request.getIssuingOrganization())
                .issueDate(request.getIssueDate())
                .expiryDate(request.getExpiryDate())
                .credentialUrl(request.getCredentialUrl())
                .build();

        return certificationRepository.save(certification);
    }

    @Override
    @Transactional
    public Certification updateCertification(UUID userId, UUID certificationId, AddCertificationRequest request) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new NotFoundException("Certification not found"));

        if (!certification.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Certification does not belong to this profile");
        }

        certification.setName(request.getName());
        certification.setIssuingOrganization(request.getIssuingOrganization());
        certification.setIssueDate(request.getIssueDate());
        certification.setExpiryDate(request.getExpiryDate());
        certification.setCredentialUrl(request.getCredentialUrl());

        return certificationRepository.save(certification);
    }

    @Override
    @Transactional
    public void deleteCertification(UUID userId, UUID certificationId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new NotFoundException("Certification not found"));

        if (!certification.getProfileId().equals(profile.getId())) {
            throw new BadRequestException("Certification does not belong to this profile");
        }

        certificationRepository.delete(certification);
    }

    @Override
    public List<Certification> getCertifications(UUID userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        return certificationRepository.findByProfileId(profile.getId());
    }

    private ProfileResponse mapToProfileResponse(JobSeekerProfile profile) {
        return ProfileResponse.builder()
                .id(profile.getId())
                .userId(profile.getUserId())
                .fullName(profile.getFullName())
                .headline(profile.getHeadline())
                .summary(profile.getSummary())
                .currentLocation(profile.getCurrentLocation())
                .preferredLocations(profile.getPreferredLocations())
                .currentSalary(profile.getCurrentSalary())
                .expectedSalary(profile.getExpectedSalary())
                .noticePeriodDays(profile.getNoticePeriodDays())
                .profileVisibility(profile.getProfileVisibility())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
