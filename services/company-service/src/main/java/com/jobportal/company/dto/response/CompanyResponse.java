package com.jobportal.company.dto.response;

import com.jobportal.company.entity.Company;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Company response")
public class CompanyResponse {

    @Schema(description = "Company ID")
    private UUID id;

    @Schema(description = "Company name")
    private String name;

    @Schema(description = "Company slug")
    private String slug;

    @Schema(description = "Company description")
    private String description;

    @Schema(description = "Logo URL")
    private String logoUrl;

    @Schema(description = "Website")
    private String website;

    @Schema(description = "Industry")
    private String industry;

    @Schema(description = "Company size")
    private Company.CompanySize companySize;

    @Schema(description = "Headquarters location")
    private String headquartersLocation;

    @Schema(description = "Founded year")
    private Integer foundedYear;

    @Schema(description = "Company status")
    private Company.CompanyStatus status;

    @Schema(description = "Created timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Updated timestamp")
    private LocalDateTime updatedAt;
}
