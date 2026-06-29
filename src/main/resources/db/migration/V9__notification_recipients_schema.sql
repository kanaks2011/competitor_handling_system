CREATE TABLE notification_recipients (
    id                      BIGSERIAL PRIMARY KEY,
    email                   VARCHAR(255) NOT NULL UNIQUE,
    name                    VARCHAR(200),
    alert_enabled           BOOLEAN NOT NULL DEFAULT TRUE,
    weekly_report_enabled   BOOLEAN NOT NULL DEFAULT TRUE,
    active                  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notification_recipients_active_alerts
    ON notification_recipients (active, alert_enabled);

CREATE INDEX idx_notification_recipients_active_weekly
    ON notification_recipients (active, weekly_report_enabled);
