ALTER TABLE probe_logs_hourly
    ADD COLUMN checks_degraded INT NOT NULL DEFAULT 0;
