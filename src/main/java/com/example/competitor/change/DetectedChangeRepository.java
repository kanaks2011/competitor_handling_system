package com.example.competitor.change;

import com.example.competitor.competitor.SourceType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DetectedChangeRepository extends JpaRepository<DetectedChange, Long>, JpaSpecificationExecutor<DetectedChange> {

    long countByCompetitorIdAndDetectedAtGreaterThanEqual(Long competitorId, Instant since);

    long countByCompetitorIdAndChangeStatusAndDetectedAtGreaterThanEqual(
            Long competitorId,
            ChangeStatus changeStatus,
            Instant since
    );

    long countByCompetitorSourceId(Long sourceId);

    long countByCompetitorSourceIdAndChangeStatus(Long sourceId, ChangeStatus changeStatus);

    List<DetectedChange> findByCompetitorIdOrderByDetectedAtDesc(Long competitorId, Pageable pageable);

    Optional<DetectedChange> findTopByCompetitorSourceIdOrderByDetectedAtDesc(Long sourceId);

    Optional<DetectedChange> findTopByCompetitorIdOrderByDetectedAtDesc(Long competitorId);

    @Query("""
            SELECT dc FROM DetectedChange dc
            WHERE dc.changeStatus = com.example.competitor.change.ChangeStatus.SIGNIFICANT
            AND NOT EXISTS (
                SELECT 1 FROM CompetitorEvent ce
                WHERE ce.detectedChange = dc
                AND ce.analysisStatus IN (
                    com.example.competitor.event.AnalysisStatus.DONE,
                    com.example.competitor.event.AnalysisStatus.PENDING
                )
            )
            ORDER BY dc.detectedAt ASC
            """)
    List<DetectedChange> findSignificantChangesAwaitingAnalysis();
}
