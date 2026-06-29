CREATE TABLE alerts (
    id                  BIGSERIAL PRIMARY KEY,
    competitor_event_id BIGINT NOT NULL UNIQUE REFERENCES competitor_events (id) ON DELETE CASCADE,
    competitor_id       BIGINT NOT NULL REFERENCES competitors (id) ON DELETE CASCADE,
    urgency_level       VARCHAR(20) NOT NULL,
    title               VARCHAR(500) NOT NULL,
    summary             TEXT,
    email_sent          BOOLEAN NOT NULL DEFAULT FALSE,
    email_sent_at       TIMESTAMPTZ,
    email_error         TEXT,
    read_at             TIMESTAMPTZ,
    dismissed_at        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_alerts_competitor_id ON alerts (competitor_id);
CREATE INDEX idx_alerts_created_at ON alerts (created_at DESC);
CREATE INDEX idx_alerts_unread ON alerts (read_at, dismissed_at);
