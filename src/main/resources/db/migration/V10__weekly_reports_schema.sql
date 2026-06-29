CREATE TABLE weekly_reports (
    id                  BIGSERIAL PRIMARY KEY,
    period_start        TIMESTAMPTZ NOT NULL,
    period_end          TIMESTAMPTZ NOT NULL,
    title               VARCHAR(500) NOT NULL,
    html_content        TEXT NOT NULL,
    event_count         INT NOT NULL DEFAULT 0,
    high_urgency_count  INT NOT NULL DEFAULT 0,
    competitor_count    INT NOT NULL DEFAULT 0,
    email_sent          BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent_at       TIMESTAMPTZ,
    email_error         TEXT,
    status              VARCHAR(20) NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_weekly_reports_created_at ON weekly_reports (created_at DESC);
