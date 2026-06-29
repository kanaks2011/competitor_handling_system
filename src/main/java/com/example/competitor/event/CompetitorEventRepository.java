package com.example.competitor.event;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CompetitorEventRepository extends JpaRepository<CompetitorEvent, Long>, JpaSpecificationExecutor<CompetitorEvent> {

    Optional<CompetitorEvent> findByDetectedChangeId(Long detectedChangeId);

    List<CompetitorEvent> findByDetectedChangeIdIn(Collection<Long> detectedChangeIds);

    long countByAnalysisStatus(AnalysisStatus analysisStatus);

    List<CompetitorEvent> findByAnalysisStatus(AnalysisStatus analysisStatus);

    List<CompetitorEvent> findByAnalysisStatusAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(
            AnalysisStatus analysisStatus,
            Instant since
    );

    Page<CompetitorEvent> findByCompetitorIdOrderByCreatedAtDesc(Long competitorId, Pageable pageable);

    long countByCreatedAtGreaterThanEqual(Instant since);

    long countByCompetitorIdAndCreatedAtGreaterThanEqual(Long competitorId, Instant since);

    @Query("""
            SELECT e FROM CompetitorEvent e
            WHERE e.competitor.id = :competitorId
              AND e.createdAt >= :since
              AND e.urgencyLevel IS NOT NULL
            """)
    List<CompetitorEvent> findRecentWithUrgency(
            @Param("competitorId") Long competitorId,
            @Param("since") Instant since
    );

    @Query("""
            SELECT e FROM CompetitorEvent e
            WHERE (:competitorId IS NULL OR e.competitor.id = :competitorId)
              AND (:urgencyLevel IS NULL OR e.urgencyLevel = :urgencyLevel)
              AND e.createdAt >= :fromInstant
              AND e.createdAt < :toInstant
            ORDER BY
              CASE e.urgencyLevel
                WHEN com.example.competitor.event.RiskLevel.HIGH THEN 0
                WHEN com.example.competitor.event.RiskLevel.MEDIUM THEN 1
                WHEN com.example.competitor.event.RiskLevel.LOW THEN 2
                ELSE 3
              END,
              e.createdAt DESC
            """)
    Page<CompetitorEvent> findFeed(
            @Param("competitorId") Long competitorId,
            @Param("urgencyLevel") RiskLevel urgencyLevel,
            @Param("fromInstant") Instant fromInstant,
            @Param("toInstant") Instant toInstant,
            Pageable pageable
    );

    Optional<CompetitorEvent> findTopByCompetitorIdOrderByCreatedAtDesc(Long competitorId);
}
