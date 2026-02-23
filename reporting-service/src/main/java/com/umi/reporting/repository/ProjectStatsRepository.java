package com.umi.reporting.repository;

import com.umi.reporting.model.ProjectStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProjectStatsRepository extends JpaRepository<ProjectStats, Long> {
    Optional<ProjectStats> findByProjectId(Long projectId);
}
