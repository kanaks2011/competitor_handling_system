package com.example.competitor.crawl;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CrawlJobRepository extends JpaRepository<CrawlJob, Long> {

    Optional<CrawlJob> findFirstByCompetitor_IdOrderByCreatedAtDesc(Long competitorId);

    boolean existsByCompetitor_IdAndStatus(Long competitorId, CrawlJobStatus status);
}
