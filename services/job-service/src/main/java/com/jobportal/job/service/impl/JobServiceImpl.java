package com.jobportal.job.service.impl;

import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.ResourceNotFoundException;
import com.jobportal.common.exception.UnauthorizedException;
import com.jobportal.job.dto.request.CreateJobRequest;
import com.jobportal.job.dto.request.UpdateJobRequest;
import com.jobportal.job.dto.response.JobResponse;
import com.jobportal.job.entity.Job;
import com.jobportal.job.entity.JobSkill;
import com.jobportal.job.kafka.producer.JobEventProducer;
import com.jobportal.job.repository.JobRepository;
import com.jobportal.job.repository.JobSkillRepository;
import com.jobportal.job.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final JobEventProducer jobEventProducer;

    @Override
    @Transactional
    public JobResponse createJob(CreateJobRequest request, UUID userId) {
        log.info("Creating job: {} for user: {}", request.getTitle(), userId);

        Job job = Job.builder()
                .companyId(request.getCompanyId())
                .postedByUserId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .responsibilities(request.getResponsibilities())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .salaryCurrency(request.getSalaryCurrency() != null ? request.getSalaryCurrency() : "INR")
                .location(request.getLocation())
                .remotePolicy(request.getRemotePolicy())
                .employmentType(request.getEmploymentType())
                .experienceMinYears(request.getExperienceMinYears())
                .experienceMaxYears(request.getExperienceMaxYears())
                .build();

        job = jobRepository.save(job);

        // Save skills
        if (request.getSkills() != null) {
            for (String skill : request.getSkills()) {
                boolean isMandatory = request.getMandatorySkills() != null && 
                                     request.getMandatorySkills().contains(skill);
                JobSkill jobSkill = JobSkill.builder()
                        .jobId(job.getId())
                        .skillName(skill)
                        .isMandatory(isMandatory)
                        .build();
                jobSkillRepository.save(jobSkill);
            }
        }

        jobEventProducer.publishJobCreated(job);

        return mapToJobResponse(job);
    }

    @Override
    public JobResponse getJobById(UUID id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        return mapToJobResponse(job);
    }

    @Override
    @Transactional
    public JobResponse updateJob(UUID id, UpdateJobRequest request, UUID userId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedByUserId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to update this job");
        }

        if (request.getTitle() != null) job.setTitle(request.getTitle());
        if (request.getDescription() != null) job.setDescription(request.getDescription());
        if (request.getRequirements() != null) job.setRequirements(request.getRequirements());
        if (request.getResponsibilities() != null) job.setResponsibilities(request.getResponsibilities());
        if (request.getSalaryMin() != null) job.setSalaryMin(request.getSalaryMin());
        if (request.getSalaryMax() != null) job.setSalaryMax(request.getSalaryMax());
        if (request.getLocation() != null) job.setLocation(request.getLocation());
        if (request.getRemotePolicy() != null) job.setRemotePolicy(request.getRemotePolicy());
        if (request.getEmploymentType() != null) job.setEmploymentType(request.getEmploymentType());
        if (request.getExperienceMinYears() != null) job.setExperienceMinYears(request.getExperienceMinYears());
        if (request.getExperienceMaxYears() != null) job.setExperienceMaxYears(request.getExperienceMaxYears());

        if (request.getSkills() != null) {
            jobSkillRepository.deleteByJobId(id);
            for (String skill : request.getSkills()) {
                boolean isMandatory = request.getMandatorySkills() != null && 
                                     request.getMandatorySkills().contains(skill);
                JobSkill jobSkill = JobSkill.builder()
                        .jobId(job.getId())
                        .skillName(skill)
                        .isMandatory(isMandatory)
                        .build();
                jobSkillRepository.save(jobSkill);
            }
        }

        job = jobRepository.save(job);
        jobEventProducer.publishJobUpdated(job);

        return mapToJobResponse(job);
    }

    @Override
    @Transactional
    public void deleteJob(UUID id, UUID userId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedByUserId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to delete this job");
        }

        jobSkillRepository.deleteByJobId(id);
        jobRepository.delete(job);
        log.info("Deleted job: {}", id);
    }

    @Override
    @Transactional
    public JobResponse publishJob(UUID id, UUID userId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedByUserId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to publish this job");
        }

        if (job.getStatus() != Job.JobStatus.DRAFT) {
            throw new BadRequestException("Only draft jobs can be published");
        }

        job.setStatus(Job.JobStatus.ACTIVE);
        job.setPostedAt(LocalDateTime.now());
        job.setExpiresAt(LocalDateTime.now().plusDays(30));
        job = jobRepository.save(job);

        jobEventProducer.publishJobPublished(job);

        return mapToJobResponse(job);
    }

    @Override
    @Transactional
    public JobResponse closeJob(UUID id, UUID userId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getPostedByUserId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to close this job");
        }

        job.setStatus(Job.JobStatus.CLOSED);
        job = jobRepository.save(job);

        jobEventProducer.publishJobClosed(job);

        return mapToJobResponse(job);
    }

    @Override
    public List<JobResponse> getMyJobs(UUID userId) {
        return jobRepository.findByPostedByUserId(userId).stream()
                .map(this::mapToJobResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<JobResponse> getAllActiveJobs() {
        return jobRepository.findByStatus(Job.JobStatus.ACTIVE).stream()
                .map(this::mapToJobResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void incrementApplicantCount(UUID id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        job.setApplicantCount(job.getApplicantCount() + 1);
        jobRepository.save(job);
    }

    @Override
    @Transactional
    public void expireOldJobs() {
        List<Job> expiredJobs = jobRepository.findByStatusAndExpiresAtBefore(
                Job.JobStatus.ACTIVE, LocalDateTime.now());
        
        for (Job job : expiredJobs) {
            job.setStatus(Job.JobStatus.EXPIRED);
            jobRepository.save(job);
            jobEventProducer.publishJobExpired(job);
        }
        
        log.info("Expired {} jobs", expiredJobs.size());
    }

    private JobResponse mapToJobResponse(Job job) {
        List<String> skills = jobSkillRepository.findByJobId(job.getId()).stream()
                .map(JobSkill::getSkillName)
                .collect(Collectors.toList());

        return JobResponse.builder()
                .id(job.getId())
                .companyId(job.getCompanyId())
                .postedByUserId(job.getPostedByUserId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .responsibilities(job.getResponsibilities())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryCurrency(job.getSalaryCurrency())
                .location(job.getLocation())
                .remotePolicy(job.getRemotePolicy())
                .employmentType(job.getEmploymentType())
                .experienceMinYears(job.getExperienceMinYears())
                .experienceMaxYears(job.getExperienceMaxYears())
                .status(job.getStatus())
                .applicantCount(job.getApplicantCount())
                .viewsCount(job.getViewsCount())
                .postedAt(job.getPostedAt())
                .expiresAt(job.getExpiresAt())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .skills(skills)
                .build();
    }
}
