package com.example.competitor.competitor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompetitorSourceRepository extends JpaRepository<CompetitorSource, Long> {

    List<CompetitorSource> findByCompetitorIdOrderBySourceTypeAscIdAsc(Long competitorId);

    Optional<CompetitorSource> findByIdAndCompetitorId(Long id, Long competitorId);

    boolean existsByCompetitorIdAndSourceUrlIgnoreCase(Long competitorId, String sourceUrl);

    boolean existsByCompetitorIdAndSourceUrlIgnoreCaseAndIdNot(Long competitorId, String sourceUrl, Long id);

    @Query("SELECT COUNT(s) FROM CompetitorSource s WHERE s.competitor.id = :competitorId")
    long countByCompetitorId(@Param("competitorId") Long competitorId);

    @Query("""
            SELECT COUNT(s) FROM CompetitorSource s
            WHERE s.competitor.id = :competitorId AND s.active = true
            """)
    long countActiveByCompetitorId(@Param("competitorId") Long competitorId);

    @Query("""
            SELECT s FROM CompetitorSource s
            WHERE s.competitor.id = :competitorId AND s.active = true
            ORDER BY s.sourceType ASC, s.id ASC
            """)
    List<CompetitorSource> findActiveByCompetitorId(@Param("competitorId") Long competitorId);
}
