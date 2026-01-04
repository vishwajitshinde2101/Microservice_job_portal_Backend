package com.jobportal.company.dto.response;

import com.jobportal.company.entity.CompanyAdmin;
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
@Schema(description = "Company admin response")
public class CompanyAdminResponse {

    @Schema(description = "Admin ID")
    private UUID id;

    @Schema(description = "Company ID")
    private UUID companyId;

    @Schema(description = "User ID")
    private UUID userId;

    @Schema(description = "Admin role")
    private CompanyAdmin.CompanyRole role;

    @Schema(description = "Added timestamp")
    private LocalDateTime addedAt;
}
