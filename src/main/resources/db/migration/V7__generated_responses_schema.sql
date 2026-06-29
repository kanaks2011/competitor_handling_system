CREATE TABLE generated_responses (
    id                      BIGSERIAL PRIMARY KEY,
    competitor_event_id     BIGINT NOT NULL UNIQUE REFERENCES competitor_events (id) ON DELETE CASCADE,
    status                  VARCHAR(20) NOT NULL,
    counter_positioning     TEXT,
    battlecard_update       TEXT,
    campaign_idea           TEXT,
    social_post_idea        TEXT,
    email_angle             TEXT,
    objection_handling_note TEXT,
    raw_response            TEXT,
    error_message           TEXT,
    generated_at            TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_generated_responses_event_id ON generated_responses (competitor_event_id);
