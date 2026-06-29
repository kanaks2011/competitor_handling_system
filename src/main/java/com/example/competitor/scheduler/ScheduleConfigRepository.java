package com.example.competitor.scheduler;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScheduleConfigRepository extends JpaRepository<ScheduleConfig, Long> {

    Optional<ScheduleConfig> findFirstByOrderByIdAsc();
}
