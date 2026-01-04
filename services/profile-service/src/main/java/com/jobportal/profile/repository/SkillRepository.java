package com.jobportal.profile.repository;

import com.jobportal.profile.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SkillRepository extends JpaRepository<Skill, UUID> {
    List<Skill> findByProfileId(UUID profileId);
    void deleteByProfileId(UUID profileId);
}
