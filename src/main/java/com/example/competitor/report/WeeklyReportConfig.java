package com.example.competitor.report;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "weekly_report_config")
@Getter
@Setter
@NoArgsConstructor
public class WeeklyReportConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "day_of_week", nullable = false)
    private int dayOfWeek = 1;

    @Column(name = "run_hour", nullable = false)
    private int runHour = 8;

    @Column(name = "run_minute", nullable = false)
    private int runMinute = 0;

    @Column(nullable = false, length = 64)
    private String timezone = "Asia/Dhaka";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
