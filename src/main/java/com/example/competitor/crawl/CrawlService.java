package com.example.competitor.crawl;

import com.example.competitor.change.DiffService;
import com.example.competitor.competitor.Competitor;
import com.example.competitor.competitor.CompetitorRepository;
import com.example.competitor.competitor.CompetitorSource;
import com.example.competitor.competitor.CompetitorSourceRepository;
import com.example.competitor.crawl.dto.CrawlJobResponse;
import com.example.competitor.exception.BadRequestException;
import com.example.competitor.exception.ConflictException;
import com.example.competitor.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class CrawlService {

    public enum ScheduledCrawlResult {
        SUCCESS,
        FAILED,
        SKIPPED_RUNNING,
        SKIPPED_NO_SOURCES
    }

    private final CompetitorRepository competitorRepository;
    private final CompetitorSourceRepository sourceRepository;
    private final CrawlJobRepository crawlJobRepository;
    private final PageSnapshotRepository pageSnapshotRepository;
    private final FirecrawlClient firecrawlClient;
    private final DiffService diffService;

    public CrawlService(
            CompetitorRepository competitorRepository,
            CompetitorSourceRepository sourceRepository,
            CrawlJobRepository crawlJobRepository,
            PageSnapshotRepository pageSnapshotRepository,
            FirecrawlClient firecrawlClient,
            DiffService diffService
    ) {
        this.competitorRepository = competitorRepository;
        this.sourceRepository = sourceRepository;
        this.crawlJobRepository = crawlJobRepository;
        this.pageSnapshotRepository = pageSnapshotRepository;
        this.firecrawlClient = firecrawlClient;
        this.diffService = diffService;
    }

    @Transactional
    public CrawlJobResponse runCrawl(Long competitorId) {
        if (!competitorRepository.existsById(competitorId)) {
            throw new NotFoundException("Competitor not found");
        }

        if (crawlJobRepository.existsByCompetitor_IdAndStatus(competitorId, CrawlJobStatus.RUNNING)) {
            throw new ConflictException("A crawl is already running for this competitor");
        }

        List<CompetitorSource> sources = sourceRepository.findActiveByCompetitorId(competitorId);
        if (sources.isEmpty()) {
            throw new BadRequestException("No active source URLs found for this competitor");
        }

        return executeCrawl(competitorId, sources);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ScheduledCrawlResult runCrawlScheduled(Long competitorId) {
        if (!competitorRepository.existsById(competitorId)) {
            return ScheduledCrawlResult.FAILED;
        }

        if (crawlJobRepository.existsByCompetitor_IdAndStatus(competitorId, CrawlJobStatus.RUNNING)) {
            return ScheduledCrawlResult.SKIPPED_RUNNING;
        }

        List<CompetitorSource> sources = sourceRepository.findActiveByCompetitorId(competitorId);
        if (sources.isEmpty()) {
            return ScheduledCrawlResult.SKIPPED_NO_SOURCES;
        }

        try {
            CrawlJobResponse response = executeCrawl(competitorId, sources);
            if (response.status() == CrawlJobStatus.FAILED && response.sourcesSuccess() == 0) {
                return ScheduledCrawlResult.FAILED;
            }
            return ScheduledCrawlResult.SUCCESS;
        } catch (Exception ex) {
            return ScheduledCrawlResult.FAILED;
        }
    }

    @Transactional(readOnly = true)
    public CrawlJobResponse getLatestCrawlJob(Long competitorId) {
        if (!competitorRepository.existsById(competitorId)) {
            throw new NotFoundException("Competitor not found");
        }

        CrawlJob job = crawlJobRepository.findFirstByCompetitor_IdOrderByCreatedAtDesc(competitorId)
                .orElseThrow(() -> new NotFoundException("No crawl jobs found for this competitor"));

        job.getCompetitor().getId();
        return CrawlJobResponse.summary(job);
    }

    private CrawlJobResponse executeCrawl(Long competitorId, List<CompetitorSource> sources) {
        Competitor competitor = competitorRepository.findById(competitorId)
                .orElseThrow(() -> new NotFoundException("Competitor not found"));

        CrawlJob job = new CrawlJob();
        job.setCompetitor(competitor);
        job.setStatus(CrawlJobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        job.setSourcesTotal(sources.size());
        job = crawlJobRepository.save(job);

        List<PageSnapshot> snapshots = new ArrayList<>();
        int successCount = 0;
        int failedCount = 0;

        for (CompetitorSource source : sources) {
            PageSnapshot snapshot = scrapeSource(job, source);
            snapshots.add(snapshot);
            if (snapshot.getStatus() == SnapshotStatus.SUCCESS) {
                successCount++;
            } else {
                failedCount++;
            }
        }

        job.setSourcesSuccess(successCount);
        job.setSourcesFailed(failedCount);
        job.setFinishedAt(Instant.now());
        job.setStatus(failedCount == sources.size() ? CrawlJobStatus.FAILED : CrawlJobStatus.DONE);
        if (failedCount == sources.size()) {
            job.setErrorMessage("All source URLs failed to crawl");
        }

        crawlJobRepository.save(job);
        return CrawlJobResponse.from(job, snapshots);
    }

    private PageSnapshot scrapeSource(CrawlJob job, CompetitorSource source) {
        PageSnapshot snapshot = new PageSnapshot();
        snapshot.setCrawlJob(job);
        snapshot.setCompetitorSource(source);
        snapshot.setSourceUrl(source.getSourceUrl());

        try {
            FirecrawlClient.FirecrawlScrapeResult result = firecrawlClient.scrape(source.getSourceUrl());
            snapshot.setContentText(result.markdown());
            snapshot.setContentFormat("markdown");
            snapshot.setStatus(SnapshotStatus.SUCCESS);
            snapshot.setScrapedAt(Instant.now());
        } catch (Exception ex) {
            snapshot.setStatus(SnapshotStatus.FAILED);
            snapshot.setErrorMessage(ex.getMessage());
            snapshot.setScrapedAt(Instant.now());
        }

        PageSnapshot saved = pageSnapshotRepository.save(snapshot);
        if (saved.getStatus() == SnapshotStatus.SUCCESS) {
            diffService.analyzeSnapshot(saved);
        }
        return saved;
    }
}
