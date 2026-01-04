package com.jobportal.company.repository;

import com.jobportal.company.entity.CompanyAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyAdminRepository extends JpaRepository<CompanyAdmin, UUID> {
    List<CompanyAdmin> findByUserId(UUID userId);
    List<CompanyAdmin> findByCompanyId(UUID companyId);
    Optional<CompanyAdmin> findByCompanyIdAndUserId(UUID companyId, UUID userId);
    boolean existsByCompanyIdAndUserId(UUID companyId, UUID userId);
}
