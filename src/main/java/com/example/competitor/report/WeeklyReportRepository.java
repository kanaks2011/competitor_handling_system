package com.example.competitor.report;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeeklyReportRepository extends JpaRepository<WeeklyReport, Long> {

    Page<WeeklyReport> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByEmailErrorIsNotNull();
}
