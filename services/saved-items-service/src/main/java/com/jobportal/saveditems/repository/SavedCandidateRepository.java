package com.jobportal.saveditems.repository;

import com.jobportal.saveditems.entity.SavedCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SavedCandidateRepository extends JpaRepository<SavedCandidate, UUID> {
    List<SavedCandidate> findByUserId(UUID userId);
    void deleteByUserIdAndCandidateUserId(UUID userId, UUID candidateUserId);
}
