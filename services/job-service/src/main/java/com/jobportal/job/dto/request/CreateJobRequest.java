package com.jobportal.job.dto.request;

import com.jobportal.job.entity.Job;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobRequest {

    @NotNull(message = "Company ID is required")
    private UUID companyId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    private String requirements;
    private String responsibilities;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private String location;
    
    @NotNull(message = "Employment type is required")
    private Job.EmploymentType employmentType;
    
    private Job.RemotePolicy remotePolicy;
    private Integer experienceMinYears;
    private Integer experienceMaxYears;
    private List<String> skills;
    private List<String> mandatorySkills;
}
