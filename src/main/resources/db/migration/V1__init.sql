CREATE TABLE purchases
(
    id          BIGSERIAL PRIMARY KEY,
    aggregate_id UUID NOT NULL,
    title       VARCHAR(255) NOT NULL,
    price       NUMERIC(12, 2) NOT NULL,
    category    VARCHAR(255) NOT NULL,
    priority    VARCHAR(50) NOT NULL,
    purchased   BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    purchased_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE outbox_events
(
    id             UUID PRIMARY KEY,
    aggregate_id   UUID NOT NULL,
    event_type     VARCHAR(255) NOT NULL,
    payload        TEXT,
    correlation_id VARCHAR(255) NOT NULL,
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    published_at   TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_outbox_events_correlation_id ON outbox_events (correlation_id);
CREATE INDEX idx_outbox_events_published_at ON outbox_events (published_at);
CREATE INDEX idx_purchases_aggregate_id ON purchases (aggregate_id);
