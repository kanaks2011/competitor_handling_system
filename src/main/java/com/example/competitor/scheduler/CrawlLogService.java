package com.example.competitor.scheduler;

import com.example.competitor.scheduler.dto.CrawlLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrawlLogService {

    private final CrawlLogRepository crawlLogRepository;

    public CrawlLogService(CrawlLogRepository crawlLogRepository) {
        this.crawlLogRepository = crawlLogRepository;
    }

    @Transactional(readOnly = true)
    public Page<CrawlLogResponse> getLogs(Pageable pageable) {
        return crawlLogRepository.findAllByOrderByStartedAtDesc(pageable)
                .map(CrawlLogResponse::from);
    }
}
