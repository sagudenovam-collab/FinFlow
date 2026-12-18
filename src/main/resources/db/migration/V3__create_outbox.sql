CREATE TABLE outbox (
                        id UUID PRIMARY KEY,
                        event_type VARCHAR(100) NOT NULL,
                        payload TEXT NOT NULL,
                        created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        processed_at TIMESTAMPTZ
);