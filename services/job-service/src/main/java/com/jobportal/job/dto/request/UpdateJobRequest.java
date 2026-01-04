package com.jobportal.job.dto.request;

import com.jobportal.job.entity.Job;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateJobRequest {
    private String title;
    private String description;
    private String requirements;
    private String responsibilities;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String location;
    private Job.RemotePolicy remotePolicy;
    private Job.EmploymentType employmentType;
    private Integer experienceMinYears;
    private Integer experienceMaxYears;
    private List<String> skills;
    private List<String> mandatorySkills;
}
