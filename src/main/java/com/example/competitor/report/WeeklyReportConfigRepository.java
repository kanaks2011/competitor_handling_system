package com.example.competitor.report;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WeeklyReportConfigRepository extends JpaRepository<WeeklyReportConfig, Long> {

    Optional<WeeklyReportConfig> findFirstByOrderByIdAsc();
}
