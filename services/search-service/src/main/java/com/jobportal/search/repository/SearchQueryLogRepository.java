package com.jobportal.search.repository;

import com.jobportal.search.entity.SearchQueryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SearchQueryLogRepository extends JpaRepository<SearchQueryLog, UUID> {
}
