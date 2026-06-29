CREATE TABLE competitor_events (
    id                   BIGSERIAL PRIMARY KEY,
    detected_change_id   BIGINT NOT NULL UNIQUE REFERENCES detected_changes (id) ON DELETE CASCADE,
    competitor_id        BIGINT NOT NULL REFERENCES competitors (id) ON DELETE CASCADE,
    competitor_source_id BIGINT NOT NULL REFERENCES competitor_sources (id) ON DELETE CASCADE,
    analysis_status      VARCHAR(20) NOT NULL,
    change_type          VARCHAR(200),
    main_message         TEXT,
    target_audience      TEXT,
    offer                TEXT,
    cta                  TEXT,
    positioning_angle    TEXT,
    sales_risk           VARCHAR(20),
    urgency_level        VARCHAR(20),
    raw_response         TEXT,
    error_message        TEXT,
    analyzed_at          TIMESTAMPTZ,
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_competitor_events_competitor_id ON competitor_events (competitor_id);
CREATE INDEX idx_competitor_events_detected_change_id ON competitor_events (detected_change_id);
CREATE INDEX idx_competitor_events_created_at ON competitor_events (created_at DESC);
