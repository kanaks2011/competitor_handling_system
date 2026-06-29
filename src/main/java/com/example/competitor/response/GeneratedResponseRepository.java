package com.example.competitor.response;

import com.example.competitor.event.AnalysisStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneratedResponseRepository extends JpaRepository<GeneratedResponse, Long> {

    Optional<GeneratedResponse> findByCompetitorEventId(Long competitorEventId);

    long countByStatus(AnalysisStatus status);
}
