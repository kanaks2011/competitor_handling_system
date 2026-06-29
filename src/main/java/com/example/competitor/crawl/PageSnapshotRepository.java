package com.example.competitor.crawl;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PageSnapshotRepository extends JpaRepository<PageSnapshot, Long> {

    List<PageSnapshot> findByCrawlJobIdOrderByIdAsc(Long crawlJobId);

    Optional<PageSnapshot> findTopByCompetitorSource_IdAndStatusAndIdNotOrderByScrapedAtDescIdDesc(
            Long competitorSourceId,
            SnapshotStatus status,
            Long id
    );
}
