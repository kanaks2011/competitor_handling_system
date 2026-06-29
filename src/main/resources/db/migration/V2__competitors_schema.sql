CREATE TABLE competitors (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(200) NOT NULL,
    website_url  VARCHAR(500),
    description  TEXT,
    active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE competitor_sources (
    id             BIGSERIAL PRIMARY KEY,
    competitor_id  BIGINT NOT NULL REFERENCES competitors (id) ON DELETE CASCADE,
    source_type    VARCHAR(50) NOT NULL,
    source_url     VARCHAR(1000) NOT NULL,
    active         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_competitor_source_url UNIQUE (competitor_id, source_url)
);

CREATE INDEX idx_competitors_active ON competitors (active);
CREATE INDEX idx_competitor_sources_competitor_id ON competitor_sources (competitor_id);
CREATE INDEX idx_competitor_sources_type ON competitor_sources (source_type);
