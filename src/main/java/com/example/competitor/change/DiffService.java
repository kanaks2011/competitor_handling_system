package com.example.competitor.change;

import com.example.competitor.change.ChangeStatus;
import com.example.competitor.competitor.CompetitorSource;
import com.example.competitor.crawl.PageSnapshot;
import com.example.competitor.crawl.PageSnapshotRepository;
import com.example.competitor.crawl.SnapshotStatus;
import com.github.difflib.DiffUtils;
import com.github.difflib.UnifiedDiffUtils;
import com.github.difflib.patch.Patch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class DiffService {

    private static final Logger log = LoggerFactory.getLogger(DiffService.class);

    private final PageSnapshotRepository pageSnapshotRepository;
    private final DetectedChangeRepository detectedChangeRepository;
    private final ApplicationEventPublisher eventPublisher;

    public DiffService(
            PageSnapshotRepository pageSnapshotRepository,
            DetectedChangeRepository detectedChangeRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.pageSnapshotRepository = pageSnapshotRepository;
        this.detectedChangeRepository = detectedChangeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public DetectedChange analyzeSnapshot(PageSnapshot current) {
        if (current.getStatus() != SnapshotStatus.SUCCESS || current.getContentText() == null) {
            return null;
        }

        CompetitorSource source = current.getCompetitorSource();
        source.getCompetitor().getId();

        PageSnapshot previous = pageSnapshotRepository
                .findTopByCompetitorSource_IdAndStatusAndIdNotOrderByScrapedAtDescIdDesc(
                        source.getId(),
                        SnapshotStatus.SUCCESS,
                        current.getId()
                )
                .orElse(null);

        DetectedChange change = new DetectedChange();
        change.setCompetitor(source.getCompetitor());
        change.setCompetitorSource(source);
        change.setCurrentSnapshot(current);
        change.setPreviousSnapshot(previous);
        change.setSourceType(source.getSourceType());
        change.setSourceUrl(current.getSourceUrl());
        change.setDetectedAt(current.getScrapedAt());

        if (previous == null) {
            change.setChangeStatus(ChangeStatus.FIRST_SNAPSHOT);
            change.setSignificanceLevel(SignificanceLevel.NONE);
            change.setSignificanceScore(0);
            change.setSignificant(false);
            change.setSummary("First successful snapshot — nothing to compare yet");
            return detectedChangeRepository.save(change);
        }

        List<String> previousLines = toLines(previous.getContentText());
        List<String> currentLines = toLines(current.getContentText());

        Patch<String> rawPatch = DiffUtils.diff(previousLines, currentLines);
        Patch<String> filteredPatch = DiffHtmlRenderer.filterNoise(rawPatch);
        SignificanceScorer.ScoreResult score = SignificanceScorer.score(
                filteredPatch,
                previousLines.size(),
                currentLines.size()
        );

        change.setLinesAdded(score.linesAdded());
        change.setLinesRemoved(score.linesRemoved());
        change.setSignificanceScore(score.score());
        change.setSignificanceLevel(score.level());
        change.setSignificant(score.significant());

        if (score.linesAdded() == 0 && score.linesRemoved() == 0) {
            if (rawPatch.getDeltas().isEmpty()) {
                change.setChangeStatus(ChangeStatus.NO_CHANGE);
                change.setSummary("No content changes detected");
            } else {
                change.setChangeStatus(ChangeStatus.TRIVIAL);
                change.setSummary("Only trivial changes detected (dates, cookies, ads, footer)");
            }
            return detectedChangeRepository.save(change);
        }

        List<String> unifiedDiff = UnifiedDiffUtils.generateUnifiedDiff(
                "previous",
                "current",
                previousLines,
                filteredPatch,
                3
        );
        String diffUnified = String.join("\n", unifiedDiff);
        String diffHtml = DiffHtmlRenderer.render(filteredPatch);

        change.setDiffUnified(diffUnified);
        change.setDiffHtml(diffHtml);
        change.setChangeStatus(score.significant() ? ChangeStatus.SIGNIFICANT : ChangeStatus.TRIVIAL);
        change.setSummary(buildSummary(score.linesAdded(), score.linesRemoved(), score.level(), score.significant()));

        DetectedChange saved = detectedChangeRepository.save(change);
        log.info(
                "Change detected for source {}: status={} score={} +{} -{}",
                source.getId(),
                saved.getChangeStatus(),
                saved.getSignificanceScore(),
                saved.getLinesAdded(),
                saved.getLinesRemoved()
        );
        if (saved.getChangeStatus() == ChangeStatus.SIGNIFICANT) {
            eventPublisher.publishEvent(new SignificantChangeDetectedEvent(saved.getId()));
        }
        return saved;
    }

    private static List<String> toLines(String content) {
        return Arrays.stream(content.replace("\r\n", "\n").split("\n"))
                .map(NoiseFilter::normalize)
                .toList();
    }

    private static String buildSummary(int added, int removed, SignificanceLevel level, boolean significant) {
        StringBuilder summary = new StringBuilder();
        if (added > 0) {
            summary.append(added).append(" line(s) added");
        }
        if (removed > 0) {
            if (!summary.isEmpty()) {
                summary.append(", ");
            }
            summary.append(removed).append(" line(s) removed");
        }
        summary.append(" · ").append(level.name().toLowerCase()).append(" significance");
        if (significant) {
            summary.append(" · worth reviewing");
        }
        return summary.toString();
    }
}
