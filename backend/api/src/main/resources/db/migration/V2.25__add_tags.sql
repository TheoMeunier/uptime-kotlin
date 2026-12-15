-- Tags on probes, and what targets them.
--
-- A maintenance window or a notification channel that targets a tag is resolved
-- when it is needed, never copied: a probe tagged `prod` tomorrow is covered by
-- every window that targets `prod`, without editing the window.

CREATE TABLE tags
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(50) NOT NULL,
    color      VARCHAR(16) NOT NULL DEFAULT 'GRAY',

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uq_tags_name ON tags (lower(name));

CREATE TABLE probe_tags
(
    probe_id UUID NOT NULL REFERENCES probes (id) ON DELETE CASCADE,
    tag_id   UUID NOT NULL REFERENCES tags (id) ON DELETE CASCADE,

    PRIMARY KEY (probe_id, tag_id)
);

CREATE INDEX idx_probe_tags_tag ON probe_tags (tag_id);

-- No cascade from `tags` on the two tables below: deleting a tag that a window
-- or a channel relies on would silently stop covering its probes.
CREATE TABLE maintenance_window_tags
(
    maintenance_window_id UUID NOT NULL REFERENCES maintenance_windows (id) ON DELETE CASCADE,
    tag_id                UUID NOT NULL REFERENCES tags (id),

    PRIMARY KEY (maintenance_window_id, tag_id)
);

CREATE INDEX idx_maintenance_window_tags_tag ON maintenance_window_tags (tag_id);

CREATE TABLE notifications_channel_tags
(
    notification_channel_id UUID NOT NULL REFERENCES notifications_channels (id) ON DELETE CASCADE,
    tag_id                  UUID NOT NULL REFERENCES tags (id),

    PRIMARY KEY (notification_channel_id, tag_id)
);

CREATE INDEX idx_notifications_channel_tags_tag ON notifications_channel_tags (tag_id);

-- The probes a window really covers: picked one by one, or carrying one of its
-- tags. UNION, not UNION ALL: a probe reached both ways counts once.
CREATE VIEW maintenance_window_targets AS
SELECT maintenance_window_id, probe_id
FROM maintenance_window_probes
UNION
SELECT wt.maintenance_window_id, pt.probe_id
FROM maintenance_window_tags wt
JOIN probe_tags pt ON pt.tag_id = wt.tag_id;
