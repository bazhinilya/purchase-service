DROP TABLE IF EXISTS outbox_events;

CREATE TABLE outbox_events
(
    id             BIGSERIAL PRIMARY KEY,
    aggregate_id   UUID NOT NULL,
    event_type     VARCHAR(255) NOT NULL,
    payload        TEXT,
    correlation_id VARCHAR(255) NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    published_at   TIMESTAMP WITH TIME ZONE,
    status         VARCHAR(50) NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX idx_outbox_events_correlation_id ON outbox_events (correlation_id);
CREATE INDEX idx_outbox_events_published_at ON outbox_events (published_at);
CREATE INDEX idx_outbox_events_status ON outbox_events (status)
    WHERE status = 'PENDING';
