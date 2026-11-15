ALTER TABLE outbox_events
    ADD COLUMN status VARCHAR(50) NOT NULL DEFAULT 'PENDING';

CREATE INDEX IF NOT EXISTS idx_outbox_events_status ON outbox_events (status)
    WHERE status = 'PENDING';
