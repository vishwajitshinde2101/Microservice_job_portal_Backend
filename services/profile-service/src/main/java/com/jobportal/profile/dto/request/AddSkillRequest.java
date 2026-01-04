package com.jobportal.profile.dto.request;

import com.jobportal.common.enums.ProficiencyLevel;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddSkillRequest {

    @NotBlank(message = "Skill name is required")
    private String skillName;

    private ProficiencyLevel proficiencyLevel;
}
