package com.jobportal.company.service;

import com.jobportal.company.dto.request.AddCompanyAdminRequest;
import com.jobportal.company.dto.request.CreateCompanyRequest;
import com.jobportal.company.dto.request.UpdateCompanyRequest;
import com.jobportal.company.dto.response.CompanyAdminResponse;
import com.jobportal.company.dto.response.CompanyResponse;

import java.util.List;
import java.util.UUID;

public interface CompanyService {
    CompanyResponse createCompany(CreateCompanyRequest request, UUID userId);
    CompanyResponse getCompanyById(UUID id);
    CompanyResponse updateCompany(UUID id, UpdateCompanyRequest request, UUID userId);
    CompanyAdminResponse addCompanyAdmin(UUID companyId, AddCompanyAdminRequest request, UUID userId);
    List<CompanyResponse> getMyCompanies(UUID userId);
}
