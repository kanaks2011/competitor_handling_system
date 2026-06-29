package com.example.competitor.competitor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompetitorRepository extends JpaRepository<Competitor, Long> {

    List<Competitor> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Competitor> findByActiveTrueOrderByNameAsc();

    long countByActiveTrue();
}
