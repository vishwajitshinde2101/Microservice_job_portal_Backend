package com.jobportal.job.dto.response;

import com.jobportal.job.entity.Job;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private UUID id;
    private UUID companyId;
    private UUID postedByUserId;
    private String title;
    private String description;
    private String requirements;
    private String responsibilities;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private String location;
    private Job.RemotePolicy remotePolicy;
    private Job.EmploymentType employmentType;
    private Integer experienceMinYears;
    private Integer experienceMaxYears;
    private Job.JobStatus status;
    private Integer applicantCount;
    private Integer viewsCount;
    private LocalDateTime postedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> skills;
}
