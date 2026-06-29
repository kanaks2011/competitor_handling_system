package com.example.competitor.competitor;

import com.example.competitor.competitor.dto.CompetitorDetailResponse;
import com.example.competitor.competitor.dto.CompetitorSummaryResponse;
import com.example.competitor.competitor.dto.CreateCompetitorRequest;
import com.example.competitor.competitor.dto.CreateSourceRequest;
import com.example.competitor.competitor.dto.SourceResponse;
import com.example.competitor.competitor.dto.UpdateCompetitorRequest;
import com.example.competitor.competitor.dto.UpdateSourceRequest;
import com.example.competitor.exception.ConflictException;
import com.example.competitor.exception.NotFoundException;
import com.example.competitor.crawl.CrawlJob;
import com.example.competitor.crawl.CrawlJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import com.example.competitor.crawl.CrawlJob;

@Service
public class CompetitorService {

    private final CompetitorRepository competitorRepository;
    private final CompetitorSourceRepository sourceRepository;
    private final CrawlJobRepository crawlJobRepository;

    public CompetitorService(
            CompetitorRepository competitorRepository,
            CompetitorSourceRepository sourceRepository,
            CrawlJobRepository crawlJobRepository
    ) {
        this.competitorRepository = competitorRepository;
        this.sourceRepository = sourceRepository;
        this.crawlJobRepository = crawlJobRepository;
    }

    @Transactional(readOnly = true)
    public List<CompetitorSummaryResponse> listCompetitors() {
        return competitorRepository.findAllByOrderByNameAsc().stream()
                .map(competitor -> {
                    CrawlJob latestJob = crawlJobRepository
                            .findFirstByCompetitor_IdOrderByCreatedAtDesc(competitor.getId())
                            .orElse(null);
                    return CompetitorSummaryResponse.from(
                            competitor,
                            (int) sourceRepository.countByCompetitorId(competitor.getId()),
                            latestJob != null ? latestJob.getStatus() : null,
                            latestJob != null ? latestJob.getFinishedAt() : null
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public CompetitorDetailResponse getCompetitor(Long id) {
        return CompetitorDetailResponse.from(findCompetitorWithSources(id));
    }

    @Transactional
    public CompetitorDetailResponse createCompetitor(CreateCompetitorRequest request) {
        String name = request.name().trim();
        if (competitorRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Competitor with this name already exists");
        }

        Competitor competitor = new Competitor();
        competitor.setName(name);
        competitor.setWebsiteUrl(normalizeOptionalUrl(request.websiteUrl()));
        competitor.setDescription(normalizeOptionalText(request.description()));
        if (request.active() != null) {
            competitor.setActive(request.active());
        }

        return CompetitorDetailResponse.from(competitorRepository.save(competitor));
    }

    @Transactional
    public CompetitorDetailResponse updateCompetitor(Long id, UpdateCompetitorRequest request) {
        Competitor competitor = findCompetitorWithSources(id);
        String name = request.name().trim();

        if (competitorRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("Competitor with this name already exists");
        }

        competitor.setName(name);
        competitor.setWebsiteUrl(normalizeOptionalUrl(request.websiteUrl()));
        competitor.setDescription(normalizeOptionalText(request.description()));

        return CompetitorDetailResponse.from(competitorRepository.save(competitor));
    }

    @Transactional
    public CompetitorDetailResponse updateCompetitorStatus(Long id, boolean active) {
        Competitor competitor = findCompetitorWithSources(id);
        competitor.setActive(active);
        return CompetitorDetailResponse.from(competitorRepository.save(competitor));
    }

    @Transactional
    public void deleteCompetitor(Long id) {
        if (!competitorRepository.existsById(id)) {
            throw new NotFoundException("Competitor not found");
        }
        competitorRepository.deleteById(id);
    }

    @Transactional
    public SourceResponse addSource(Long competitorId, CreateSourceRequest request) {
        Competitor competitor = findCompetitorWithSources(competitorId);
        String sourceUrl = normalizeRequiredUrl(request.sourceUrl());

        if (sourceRepository.existsByCompetitorIdAndSourceUrlIgnoreCase(competitorId, sourceUrl)) {
            throw new ConflictException("This source URL already exists for the competitor");
        }

        CompetitorSource source = new CompetitorSource();
        source.setSourceType(request.sourceType());
        source.setSourceUrl(sourceUrl);
        if (request.active() != null) {
            source.setActive(request.active());
        }

        competitor.addSource(source);
        competitorRepository.save(competitor);
        return SourceResponse.from(source);
    }

    @Transactional
    public SourceResponse updateSource(Long competitorId, Long sourceId, UpdateSourceRequest request) {
        CompetitorSource source = findSource(competitorId, sourceId);
        String sourceUrl = normalizeRequiredUrl(request.sourceUrl());

        if (sourceRepository.existsByCompetitorIdAndSourceUrlIgnoreCaseAndIdNot(
                competitorId, sourceUrl, sourceId)) {
            throw new ConflictException("This source URL already exists for the competitor");
        }

        source.setSourceType(request.sourceType());
        source.setSourceUrl(sourceUrl);
        source.setActive(request.active());

        return SourceResponse.from(sourceRepository.save(source));
    }

    @Transactional
    public void deleteSource(Long competitorId, Long sourceId) {
        CompetitorSource source = findSource(competitorId, sourceId);
        sourceRepository.delete(source);
    }

    private Competitor findCompetitorWithSources(Long id) {
        Competitor competitor = competitorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Competitor not found"));
        competitor.getSources().size();
        return competitor;
    }

    private CompetitorSource findSource(Long competitorId, Long sourceId) {
        return sourceRepository.findByIdAndCompetitorId(sourceId, competitorId)
                .orElseThrow(() -> new NotFoundException("Source not found"));
    }

    private String normalizeOptionalUrl(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeRequiredUrl(String value) {
        return value.trim();
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
