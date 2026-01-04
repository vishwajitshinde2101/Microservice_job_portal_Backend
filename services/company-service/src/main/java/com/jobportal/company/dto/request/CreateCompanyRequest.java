package com.jobportal.company.dto.request;

import com.jobportal.company.entity.Company;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new company")
public class CreateCompanyRequest {

    @NotBlank(message = "Company name is required")
    @Schema(description = "Company name", example = "Tech Corp")
    private String name;

    @Schema(description = "Company description", example = "Leading technology company")
    private String description;

    @Schema(description = "Company logo URL", example = "https://example.com/logo.png")
    private String logoUrl;

    @Schema(description = "Company website", example = "https://techcorp.com")
    private String website;

    @Schema(description = "Industry", example = "Technology")
    private String industry;

    @NotNull(message = "Company size is required")
    @Schema(description = "Company size", example = "FIFTY_ONE_TO_TWO_HUNDRED")
    private Company.CompanySize companySize;

    @Schema(description = "Headquarters location", example = "Bangalore, India")
    private String headquartersLocation;

    @Schema(description = "Founded year", example = "2010")
    private Integer foundedYear;
}
