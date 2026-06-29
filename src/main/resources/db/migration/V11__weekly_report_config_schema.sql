CREATE TABLE weekly_report_config (
    id           BIGSERIAL PRIMARY KEY,
    enabled      BOOLEAN NOT NULL DEFAULT TRUE,
    day_of_week  INT NOT NULL DEFAULT 1 CHECK (day_of_week BETWEEN 1 AND 7),
    run_hour     INT NOT NULL DEFAULT 8 CHECK (run_hour BETWEEN 0 AND 23),
    run_minute   INT NOT NULL DEFAULT 0 CHECK (run_minute BETWEEN 0 AND 59),
    timezone     VARCHAR(64) NOT NULL DEFAULT 'Asia/Dhaka',
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO weekly_report_config (enabled, day_of_week, run_hour, run_minute, timezone)
VALUES (TRUE, 1, 8, 0, 'Asia/Dhaka');
