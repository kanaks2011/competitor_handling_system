CREATE TABLE schedule_config (
    id             BIGSERIAL PRIMARY KEY,
    enabled        BOOLEAN NOT NULL DEFAULT FALSE,
    frequency      VARCHAR(20) NOT NULL DEFAULT 'DAILY',
    run_hour       INT NOT NULL DEFAULT 6 CHECK (run_hour BETWEEN 0 AND 23),
    run_minute     INT NOT NULL DEFAULT 0 CHECK (run_minute BETWEEN 0 AND 59),
    day_of_week    INT CHECK (day_of_week BETWEEN 1 AND 7),
    timezone       VARCHAR(64) NOT NULL DEFAULT 'Asia/Dhaka',
    last_run_at    TIMESTAMPTZ,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE crawl_logs (
    id                   BIGSERIAL PRIMARY KEY,
    trigger_type         VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    status               VARCHAR(20) NOT NULL,
    started_at           TIMESTAMPTZ NOT NULL,
    finished_at          TIMESTAMPTZ,
    competitors_total    INT NOT NULL DEFAULT 0,
    competitors_success  INT NOT NULL DEFAULT 0,
    competitors_failed   INT NOT NULL DEFAULT 0,
    competitors_skipped  INT NOT NULL DEFAULT 0,
    error_message        TEXT,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO schedule_config (enabled, frequency, run_hour, run_minute, timezone)
VALUES (FALSE, 'DAILY', 6, 0, 'Asia/Dhaka');

CREATE INDEX idx_crawl_logs_started_at ON crawl_logs (started_at DESC);
