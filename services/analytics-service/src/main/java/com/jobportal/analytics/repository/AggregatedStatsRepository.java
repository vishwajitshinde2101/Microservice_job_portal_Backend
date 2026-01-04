package com.jobportal.analytics.repository;

import com.jobportal.analytics.entity.AggregatedStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AggregatedStatsRepository extends JpaRepository<AggregatedStats, UUID> {
}
