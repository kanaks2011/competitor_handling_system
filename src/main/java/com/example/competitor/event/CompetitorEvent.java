package com.example.competitor.event;

import com.example.competitor.change.DetectedChange;
import com.example.competitor.competitor.Competitor;
import com.example.competitor.competitor.CompetitorSource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "competitor_events")
@Getter
@Setter
@NoArgsConstructor
public class CompetitorEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "detected_change_id", nullable = false, unique = true)
    private DetectedChange detectedChange;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competitor_source_id", nullable = false)
    private CompetitorSource competitorSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_status", nullable = false, length = 20)
    private AnalysisStatus analysisStatus = AnalysisStatus.PENDING;

    @Column(name = "change_type", length = 200)
    private String changeType;

    @Column(name = "main_message", columnDefinition = "TEXT")
    private String mainMessage;

    @Column(name = "target_audience", columnDefinition = "TEXT")
    private String targetAudience;

    @Column(columnDefinition = "TEXT")
    private String offer;

    @Column(columnDefinition = "TEXT")
    private String cta;

    @Column(name = "positioning_angle", columnDefinition = "TEXT")
    private String positioningAngle;

    @Enumerated(EnumType.STRING)
    @Column(name = "sales_risk", length = 20)
    private RiskLevel salesRisk;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency_level", length = 20)
    private RiskLevel urgencyLevel;

    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "analyzed_at")
    private Instant analyzedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
