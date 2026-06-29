package com.example.competitor.crawl;

import com.example.competitor.crawl.dto.CrawlJobResponse;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crawl")
@Validated
public class CrawlController {

    private final CrawlService crawlService;

    public CrawlController(CrawlService crawlService) {
        this.crawlService = crawlService;
    }

    @PostMapping("/run/{competitorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CrawlJobResponse runCrawl(@PathVariable @Min(1) Long competitorId) {
        return crawlService.runCrawl(competitorId);
    }

    @GetMapping("/competitors/{competitorId}/latest")
    public CrawlJobResponse getLatestCrawlJob(@PathVariable @Min(1) Long competitorId) {
        return crawlService.getLatestCrawlJob(competitorId);
    }
}
