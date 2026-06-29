CREATE TABLE detected_changes (
    id                   BIGSERIAL PRIMARY KEY,
    competitor_id        BIGINT NOT NULL REFERENCES competitors (id) ON DELETE CASCADE,
    competitor_source_id BIGINT NOT NULL REFERENCES competitor_sources (id) ON DELETE CASCADE,
    current_snapshot_id  BIGINT NOT NULL REFERENCES page_snapshots (id) ON DELETE CASCADE,
    previous_snapshot_id BIGINT REFERENCES page_snapshots (id) ON DELETE SET NULL,
    source_type          VARCHAR(50) NOT NULL,
    source_url           VARCHAR(1000) NOT NULL,
    change_status        VARCHAR(20) NOT NULL,
    significance_level   VARCHAR(20) NOT NULL,
    significance_score   INT NOT NULL DEFAULT 0 CHECK (significance_score BETWEEN 0 AND 100),
    is_significant       BOOLEAN NOT NULL DEFAULT FALSE,
    lines_added          INT NOT NULL DEFAULT 0,
    lines_removed        INT NOT NULL DEFAULT 0,
    summary              TEXT,
    diff_unified         TEXT,
    diff_html            TEXT,
    detected_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_detected_changes_competitor_id ON detected_changes (competitor_id);
CREATE INDEX idx_detected_changes_source_id ON detected_changes (competitor_source_id);
CREATE INDEX idx_detected_changes_detected_at ON detected_changes (detected_at DESC);
CREATE INDEX idx_detected_changes_source_type ON detected_changes (source_type);
