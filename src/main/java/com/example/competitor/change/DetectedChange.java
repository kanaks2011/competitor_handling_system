package com.example.competitor.change;

import com.example.competitor.competitor.Competitor;
import com.example.competitor.competitor.CompetitorSource;
import com.example.competitor.competitor.SourceType;
import com.example.competitor.crawl.PageSnapshot;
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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "detected_changes")
@Getter
@Setter
@NoArgsConstructor
public class DetectedChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competitor_id", nullable = false)
    private Competitor competitor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competitor_source_id", nullable = false)
    private CompetitorSource competitorSource;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "current_snapshot_id", nullable = false)
    private PageSnapshot currentSnapshot;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "previous_snapshot_id")
    private PageSnapshot previousSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 50)
    private SourceType sourceType;

    @Column(name = "source_url", nullable = false, length = 1000)
    private String sourceUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_status", nullable = false, length = 20)
    private ChangeStatus changeStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "significance_level", nullable = false, length = 20)
    private SignificanceLevel significanceLevel;

    @Column(name = "significance_score", nullable = false)
    private int significanceScore;

    @Column(name = "is_significant", nullable = false)
    private boolean significant;

    @Column(name = "lines_added", nullable = false)
    private int linesAdded;

    @Column(name = "lines_removed", nullable = false)
    private int linesRemoved;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "diff_unified", columnDefinition = "TEXT")
    private String diffUnified;

    @Column(name = "diff_html", columnDefinition = "TEXT")
    private String diffHtml;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (detectedAt == null) {
            detectedAt = Instant.now();
        }
        createdAt = Instant.now();
    }
}
