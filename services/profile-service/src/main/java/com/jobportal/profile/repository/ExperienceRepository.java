package com.jobportal.profile.repository;

import com.jobportal.profile.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExperienceRepository extends JpaRepository<Experience, UUID> {
    List<Experience> findByProfileId(UUID profileId);
    void deleteByProfileId(UUID profileId);
}
