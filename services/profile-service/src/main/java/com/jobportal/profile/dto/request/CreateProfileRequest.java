package com.jobportal.profile.dto.request;

import com.jobportal.common.enums.ProfileVisibility;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateProfileRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String headline;
    private String summary;
    private String currentLocation;
    private List<String> preferredLocations;
    private Long currentSalary;
    private Long expectedSalary;
    private Integer noticePeriodDays;
    private ProfileVisibility profileVisibility;
}
