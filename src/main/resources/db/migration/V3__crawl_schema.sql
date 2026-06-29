CREATE TABLE crawl_jobs (
    id               BIGSERIAL PRIMARY KEY,
    competitor_id    BIGINT NOT NULL REFERENCES competitors (id) ON DELETE CASCADE,
    status           VARCHAR(20) NOT NULL,
    started_at       TIMESTAMPTZ,
    finished_at      TIMESTAMPTZ,
    error_message    TEXT,
    sources_total    INT NOT NULL DEFAULT 0,
    sources_success  INT NOT NULL DEFAULT 0,
    sources_failed   INT NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE page_snapshots (
    id                   BIGSERIAL PRIMARY KEY,
    crawl_job_id         BIGINT NOT NULL REFERENCES crawl_jobs (id) ON DELETE CASCADE,
    competitor_source_id BIGINT NOT NULL REFERENCES competitor_sources (id) ON DELETE CASCADE,
    source_url           VARCHAR(1000) NOT NULL,
    content_text         TEXT,
    content_format       VARCHAR(20) NOT NULL DEFAULT 'markdown',
    status               VARCHAR(20) NOT NULL,
    error_message        TEXT,
    scraped_at           TIMESTAMPTZ,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_crawl_jobs_competitor_id ON crawl_jobs (competitor_id);
CREATE INDEX idx_crawl_jobs_status ON crawl_jobs (status);
CREATE INDEX idx_page_snapshots_crawl_job_id ON page_snapshots (crawl_job_id);
CREATE INDEX idx_page_snapshots_source_id ON page_snapshots (competitor_source_id);
