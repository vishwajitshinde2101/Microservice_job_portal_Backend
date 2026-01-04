package com.jobportal.company.dto.request;

import com.jobportal.company.entity.Company;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to update company")
public class UpdateCompanyRequest {

    @Schema(description = "Company name", example = "Tech Corp Updated")
    private String name;

    @Schema(description = "Company description")
    private String description;

    @Schema(description = "Company logo URL")
    private String logoUrl;

    @Schema(description = "Company website")
    private String website;

    @Schema(description = "Industry")
    private String industry;

    @Schema(description = "Company size")
    private Company.CompanySize companySize;

    @Schema(description = "Headquarters location")
    private String headquartersLocation;

    @Schema(description = "Founded year")
    private Integer foundedYear;
}
