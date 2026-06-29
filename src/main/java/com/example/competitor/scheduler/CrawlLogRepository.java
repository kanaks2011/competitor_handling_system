package com.example.competitor.scheduler;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CrawlLogRepository extends JpaRepository<CrawlLog, Long> {

    Page<CrawlLog> findAllByOrderByStartedAtDesc(Pageable pageable);

    Optional<CrawlLog> findFirstByOrderByStartedAtDesc();
}
