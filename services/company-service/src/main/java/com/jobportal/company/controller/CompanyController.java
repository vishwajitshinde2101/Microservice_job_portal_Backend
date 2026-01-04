package com.jobportal.company.controller;

import com.jobportal.common.dto.ApiResponse;
import com.jobportal.company.dto.request.AddCompanyAdminRequest;
import com.jobportal.company.dto.request.CreateCompanyRequest;
import com.jobportal.company.dto.request.UpdateCompanyRequest;
import com.jobportal.company.dto.response.CompanyAdminResponse;
import com.jobportal.company.dto.response.CompanyResponse;
import com.jobportal.company.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "Company Management", description = "Company profile and admin management APIs")
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping
    @Operation(summary = "Create company")
    public ResponseEntity<ApiResponse<CompanyResponse>> createCompany(
            @Valid @RequestBody CreateCompanyRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        CompanyResponse response = companyService.createCompany(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Company created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get company details (PUBLIC)")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompany(@PathVariable UUID id) {
        CompanyResponse response = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update company (EMPLOYER - company admin only)")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateCompany(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCompanyRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        CompanyResponse response = companyService.updateCompany(id, request, userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Company updated successfully"));
    }

    @PostMapping("/{id}/admins")
    @Operation(summary = "Add company admin (EMPLOYER - owner only)")
    public ResponseEntity<ApiResponse<CompanyAdminResponse>> addCompanyAdmin(
            @PathVariable UUID id,
            @Valid @RequestBody AddCompanyAdminRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        CompanyAdminResponse response = companyService.addCompanyAdmin(id, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Company admin added successfully"));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my companies (EMPLOYER)")
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getMyCompanies(
            @RequestHeader("X-User-Id") UUID userId) {
        List<CompanyResponse> response = companyService.getMyCompanies(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/internal/{id}")
    @Operation(summary = "Internal endpoint for other services")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyInternal(@PathVariable UUID id) {
        CompanyResponse response = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
