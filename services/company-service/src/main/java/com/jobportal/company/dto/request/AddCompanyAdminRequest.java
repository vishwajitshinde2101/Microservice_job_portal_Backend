package com.jobportal.company.dto.request;

import com.jobportal.company.entity.CompanyAdmin;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to add company admin")
public class AddCompanyAdminRequest {

    @NotNull(message = "User ID is required")
    @Schema(description = "User ID to add as admin", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID userId;

    @NotNull(message = "Role is required")
    @Schema(description = "Admin role", example = "RECRUITER")
    private CompanyAdmin.CompanyRole role;
}
