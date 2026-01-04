package com.jobportal.company.service.impl;

import com.jobportal.common.exception.BadRequestException;
import com.jobportal.common.exception.ResourceNotFoundException;
import com.jobportal.common.exception.UnauthorizedException;
import com.jobportal.company.dto.request.AddCompanyAdminRequest;
import com.jobportal.company.dto.request.CreateCompanyRequest;
import com.jobportal.company.dto.request.UpdateCompanyRequest;
import com.jobportal.company.dto.response.CompanyAdminResponse;
import com.jobportal.company.dto.response.CompanyResponse;
import com.jobportal.company.entity.Company;
import com.jobportal.company.entity.CompanyAdmin;
import com.jobportal.company.kafka.producer.CompanyEventProducer;
import com.jobportal.company.repository.CompanyAdminRepository;
import com.jobportal.company.repository.CompanyRepository;
import com.jobportal.company.service.CompanyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyAdminRepository companyAdminRepository;
    private final CompanyEventProducer companyEventProducer;

    @Override
    @Transactional
    public CompanyResponse createCompany(CreateCompanyRequest request, UUID userId) {
        log.info("Creating company: {} for user: {}", request.getName(), userId);

        String slug = generateSlug(request.getName());
        if (companyRepository.existsBySlug(slug)) {
            throw new BadRequestException("Company with similar name already exists");
        }

        Company company = Company.builder()
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .logoUrl(request.getLogoUrl())
                .website(request.getWebsite())
                .industry(request.getIndustry())
                .companySize(request.getCompanySize())
                .headquartersLocation(request.getHeadquartersLocation())
                .foundedYear(request.getFoundedYear())
                .build();

        company = companyRepository.save(company);

        // Add creator as OWNER
        CompanyAdmin companyAdmin = CompanyAdmin.builder()
                .companyId(company.getId())
                .userId(userId)
                .role(CompanyAdmin.CompanyRole.OWNER)
                .build();
        companyAdminRepository.save(companyAdmin);

        // Publish company created event
        companyEventProducer.publishCompanyCreated(company);

        return mapToCompanyResponse(company);
    }

    @Override
    public CompanyResponse getCompanyById(UUID id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        return mapToCompanyResponse(company);
    }

    @Override
    @Transactional
    public CompanyResponse updateCompany(UUID id, UpdateCompanyRequest request, UUID userId) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        // Check if user is company admin
        CompanyAdmin companyAdmin = companyAdminRepository.findByCompanyIdAndUserId(id, userId)
                .orElseThrow(() -> new UnauthorizedException("You are not authorized to update this company"));

        if (companyAdmin.getRole() == CompanyAdmin.CompanyRole.RECRUITER) {
            throw new UnauthorizedException("Only company owners and admins can update company details");
        }

        if (request.getName() != null) {
            company.setName(request.getName());
            String newSlug = generateSlug(request.getName());
            if (!newSlug.equals(company.getSlug()) && companyRepository.existsBySlug(newSlug)) {
                throw new BadRequestException("Company with similar name already exists");
            }
            company.setSlug(newSlug);
        }
        if (request.getDescription() != null) company.setDescription(request.getDescription());
        if (request.getLogoUrl() != null) company.setLogoUrl(request.getLogoUrl());
        if (request.getWebsite() != null) company.setWebsite(request.getWebsite());
        if (request.getIndustry() != null) company.setIndustry(request.getIndustry());
        if (request.getCompanySize() != null) company.setCompanySize(request.getCompanySize());
        if (request.getHeadquartersLocation() != null) company.setHeadquartersLocation(request.getHeadquartersLocation());
        if (request.getFoundedYear() != null) company.setFoundedYear(request.getFoundedYear());

        company = companyRepository.save(company);
        return mapToCompanyResponse(company);
    }

    @Override
    @Transactional
    public CompanyAdminResponse addCompanyAdmin(UUID companyId, AddCompanyAdminRequest request, UUID userId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        // Check if requester is OWNER
        CompanyAdmin requesterAdmin = companyAdminRepository.findByCompanyIdAndUserId(companyId, userId)
                .orElseThrow(() -> new UnauthorizedException("You are not authorized to add admins"));

        if (requesterAdmin.getRole() != CompanyAdmin.CompanyRole.OWNER) {
            throw new UnauthorizedException("Only company owners can add admins");
        }

        // Check if user is already admin
        if (companyAdminRepository.existsByCompanyIdAndUserId(companyId, request.getUserId())) {
            throw new BadRequestException("User is already a company admin");
        }

        CompanyAdmin newAdmin = CompanyAdmin.builder()
                .companyId(companyId)
                .userId(request.getUserId())
                .role(request.getRole())
                .build();

        newAdmin = companyAdminRepository.save(newAdmin);
        log.info("Added user {} as {} for company {}", request.getUserId(), request.getRole(), companyId);

        return mapToCompanyAdminResponse(newAdmin);
    }

    @Override
    public List<CompanyResponse> getMyCompanies(UUID userId) {
        List<CompanyAdmin> adminRecords = companyAdminRepository.findByUserId(userId);

        return adminRecords.stream()
                .map(admin -> companyRepository.findById(admin.getCompanyId()))
                .filter(opt -> opt.isPresent())
                .map(opt -> mapToCompanyResponse(opt.get()))
                .collect(Collectors.toList());
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }

    private CompanyResponse mapToCompanyResponse(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .slug(company.getSlug())
                .description(company.getDescription())
                .logoUrl(company.getLogoUrl())
                .website(company.getWebsite())
                .industry(company.getIndustry())
                .companySize(company.getCompanySize())
                .headquartersLocation(company.getHeadquartersLocation())
                .foundedYear(company.getFoundedYear())
                .status(company.getStatus())
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }

    private CompanyAdminResponse mapToCompanyAdminResponse(CompanyAdmin admin) {
        return CompanyAdminResponse.builder()
                .id(admin.getId())
                .companyId(admin.getCompanyId())
                .userId(admin.getUserId())
                .role(admin.getRole())
                .addedAt(admin.getAddedAt())
                .build();
    }
}
