package com.example.competitor.response;

import com.example.competitor.event.AnalysisStatus;
import com.example.competitor.event.CompetitorEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "generated_responses")
@Getter
@Setter
@NoArgsConstructor
public class GeneratedResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competitor_event_id", nullable = false, unique = true)
    private CompetitorEvent competitorEvent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnalysisStatus status = AnalysisStatus.PENDING;

    @Column(name = "counter_positioning", columnDefinition = "TEXT")
    private String counterPositioning;

    @Column(name = "battlecard_update", columnDefinition = "TEXT")
    private String battlecardUpdate;

    @Column(name = "campaign_idea", columnDefinition = "TEXT")
    private String campaignIdea;

    @Column(name = "social_post_idea", columnDefinition = "TEXT")
    private String socialPostIdea;

    @Column(name = "email_angle", columnDefinition = "TEXT")
    private String emailAngle;

    @Column(name = "objection_handling_note", columnDefinition = "TEXT")
    private String objectionHandlingNote;

    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "generated_at")
    private Instant generatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
