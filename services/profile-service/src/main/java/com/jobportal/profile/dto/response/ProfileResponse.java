package com.jobportal.profile.dto.response;

import com.jobportal.common.enums.ProfileVisibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {
    private UUID id;
    private UUID userId;
    private String fullName;
    private String headline;
    private String summary;
    private String currentLocation;
    private List<String> preferredLocations;
    private Long currentSalary;
    private Long expectedSalary;
    private Integer noticePeriodDays;
    private ProfileVisibility profileVisibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
